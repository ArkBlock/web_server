package net.bit41.apiserver.controller.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.data.WebSocketOptimizeSessionData;
import net.bit41.apiserver.dto.websocket.optimize.*;
import net.bit41.apiserver.exception.ApiDatasetNotFoundException;
import net.bit41.apiserver.exception.ApiDatasetNotUploadedException;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.apiserver.repository.DatasetRepository;
import net.bit41.apiserver.task.ContainerRunner;
import net.bit41.apiserver.task.InOptimizeSocketRunnable;
import net.bit41.arkmanager.ArkManager;
import net.bit41.blockdata.InputType;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RequiredArgsConstructor
public class WebSocketOptimizeHandler extends TextWebSocketHandler {

    private final AppProps appProps;
    private final ArkManager arkManager;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final TaskExecutor taskExecutor;
    private final ObjectMapper jsonMapper;
    private final DatasetRepository datasetRepository;

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final Map<String, WebSocketOptimizeSessionData> sessionDataMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(@NotNull WebSocketSession session) throws Exception {
        log.info("The optimize websocket({}) is established.", session.getRemoteAddress());

        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(@NotNull WebSocketSession session, @NotNull CloseStatus status) throws Exception {
        sessions.remove(session);

        if (sessionDataMap.containsKey(session.getId())) {
            var sessionData = sessionDataMap.get(session.getId());

            sessionData.getRunner().exit();
            sessionData.getKeepAliveTask().cancel(true);
            sessionData.getRunTask().cancel(true);
            sessionData.getRunSockTask().cancel(true);

            sessionDataMap.remove(session.getId());
        }

        log.info("The optimize websocket({}) is closed.", session.getRemoteAddress());
    }

    @Override
    protected void handleTextMessage(@NotNull WebSocketSession session, @NotNull TextMessage message) throws Exception {
        try {
            var packet = jsonMapper.readValue(message.getPayload(), OptimizePacket.class);
            log.debug("The websocket optimize packet is received: {}", packet);

            // Check the session is initialized.
            if (packet.getId() != OptimizePacketId.Init && !sessionDataMap.containsKey(session.getId())) {
                log.error("The first optimize packet ID must be Init not {}.", packet.getId());
                session.close();
                return;
            }

            switch (packet.getId()) {
                case Init -> handleInitPacket(session, (OptimizeInitPacket) packet);

                default -> {
                    log.error("Invalid optimize packet(id = {}) is received.", packet.getId());
                    session.close();
                }
            }
        } catch (Exception ex) {
            log.error("The error is occurred when handling the websocket packet:", ex);

            var errAck = OptimizeRuntimeErrorAckPacket.builder()
                    .message(ex.getLocalizedMessage())
                    .build();
            session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(errAck)));

            session.close();
        }
    }

    private void handleInitPacket(WebSocketSession session, OptimizeInitPacket packet) throws IOException {
        if (sessionDataMap.containsKey(session.getId()))
            throw new RuntimeException("Cannot send train Init packet more than once.");

        // Check error with BlockIntelliSense.
        var errors = arkManager.getModelErrors(packet.getProject(), packet.getCodeLang());
        if (!errors.modelErrorList.isEmpty()) {
            var blockErrAck = OptimizeBlockErrorAckPacket.fromModelErrors(errors);
            session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(blockErrAck)));

            session.close();
            return;
        }

        // Init custom dataset
        var datasetPaths = new HashMap<Integer, Path>();
        for (var input : packet.getProject()
                .inputs
                .stream()
                .filter(i -> i.type == InputType.Custom)
                .toList()
        ) {
            var inputId = UUID.fromString(input.options.custom_id);
            var dataset = datasetRepository.findById(inputId)
                    .orElseThrow(() -> new ApiDatasetNotFoundException(inputId));

            if (!dataset.isUploaded()) {
                throw new ApiDatasetNotUploadedException(inputId);
            }

            datasetPaths.put(input.id, fileManager.loadDataset(inputId));
        }

        // Init ContainerRunner.
        var runner = new ContainerRunner(
                UUID.randomUUID(),
                fileManager,
                appProps.getDocker().getImages().getAiOptimizeImage(),
                arkManager.getOptimizerCode(packet.getProject(), packet.getCodeLang()).getCode(),
                datasetPaths,
                false
        );
        runner.init();

        // Init the UNIX socket for container communication.
        var serverChannel = unixSocketManager.init(runner.getRunId());

        // Init session data
        var sessionData = new WebSocketOptimizeSessionData(System.currentTimeMillis(), runner);
        sessionDataMap.put(session.getId(), sessionData);

        // Run the code.
        var runTask = CompletableFuture.supplyAsync(() -> {
            try {
                return runner.run();
            } catch (Exception ex) {
                var errAck = OptimizeRuntimeErrorAckPacket.builder()
                        .message(ex.getLocalizedMessage())
                        .build();
                try {
                    session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(errAck)));
                } catch (IOException ignored) {
                    // no-op
                }

                return null;
            }
        }, taskExecutor);
        sessionData.setRunTask(runTask);

        // The handler for internal socket.
        var sockTask = CompletableFuture.runAsync(new InOptimizeSocketRunnable(
                unixSocketManager,
                jsonMapper,
                runner.getRunId(),
                session,
                sessionData
        ), taskExecutor);
        sessionData.setRunSockTask(sockTask);

        // To prevent websocket timeout.
        var keepAliveTask = CompletableFuture.runAsync(() -> {
            while (session.isOpen()) {
                try {
                    Thread.sleep(20_000L);

                    session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(OptimizeProgressAckPacket.builder().build())));
                } catch (InterruptedException | IOException ex) {
                    // no-op
                }
            }
        }, taskExecutor);
        sessionData.setKeepAliveTask(keepAliveTask);

        // The handler to close websocket.
        CompletableFuture.allOf(runTask, sockTask).thenAccept((result) -> {
            log.info("The websocket optimize connection({}) tasks are completed!", session.getRemoteAddress());

            try {
                session.close();
            } catch (IOException e) {
                log.error("Cannot close the websocket optimize connection: {}", e.getMessage());
            }
        });

        log.info("The client({}) websocket optimize connection is initialized.", session.getRemoteAddress());
    }
}
