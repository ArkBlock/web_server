package net.bit41.apiserver.controller.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.config.props.AppProps;
import net.bit41.apiserver.controller.websocket.data.WebSocketTrainSessionData;
import net.bit41.apiserver.dto.websocket.train.*;
import net.bit41.apiserver.exception.ApiDatasetNotFoundException;
import net.bit41.apiserver.exception.ApiDatasetNotUploadedException;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.apiserver.manager.UnixSocketManager;
import net.bit41.apiserver.repository.DatasetRepository;
import net.bit41.apiserver.task.ContainerRunner;
import net.bit41.apiserver.task.InTrainSocketRunnable;
import net.bit41.apiserver.task.InTrainTestSocketRunnable;
import net.bit41.arkmanager.ArkManager;
import net.bit41.blockdata.InputType;
import net.bit41.blockdata.modeldto.ModelConfig;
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
public class WebSocketTrainHandler extends TextWebSocketHandler {

    private final AppProps appProps;
    private final ArkManager arkManager;
    private final FileManager fileManager;
    private final UnixSocketManager unixSocketManager;
    private final TaskExecutor taskExecutor;
    private final ObjectMapper jsonMapper;
    private final DatasetRepository datasetRepository;

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final Map<String, WebSocketTrainSessionData> sessionDataMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(@NotNull WebSocketSession session) throws Exception {
        log.info("The train websocket({}) is established.", session.getRemoteAddress());

        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(@NotNull WebSocketSession session, @NotNull CloseStatus status) throws Exception {
        sessions.remove(session);

        if (sessionDataMap.containsKey(session.getId())) {
            var sessionData = sessionDataMap.get(session.getId());

            sessionData.getRunner().exit();
            sessionData.getRunTask().cancel(true);
            sessionData.getRunSockTask().cancel(true);

            sessionDataMap.remove(session.getId());
        }

        log.info("The train websocket({}) is closed.", session.getRemoteAddress());
    }

    @Override
    protected void handleTextMessage(@NotNull WebSocketSession session, @NotNull TextMessage message) throws Exception {
        try {
            var packet = jsonMapper.readValue(message.getPayload(), TrainPacket.class);
            log.debug("The websocket train packet is received: {}", packet);

            // Check the session is initialized.
            if (packet.getId() != TrainPacketId.Init && !sessionDataMap.containsKey(session.getId())) {
                log.error("The first train packet ID must be Init not {}.", packet.getId());
                session.close();
                return;
            }

            // Check the session is train completed.
            if (packet.getId() == TrainPacketId.TestInit
                    && sessionDataMap.containsKey(session.getId())
                    && !sessionDataMap.get(session.getId()).isTrainCompleted()
            ) {
                log.error("Cannot send TestInit packet before the train is completed.");
                session.close();
                return;
            }

            switch (packet.getId()) {
                case Init -> handleInitPacket(session, (TrainInitPacket) packet);

                case TestInit -> handleTestInitPacket(session, (TrainTestInitPacket) packet);

                default -> {
                    log.error("Invalid train packet(id = {}) is received.", packet.getId());
                    session.close();
                }
            }
        } catch (Exception ex) {
            log.error("The error is occurred when handling the websocket packet:", ex);

            var errAck = TrainRuntimeErrorAckPacket.builder()
                    .message(ex.getLocalizedMessage())
                    .build();
            session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(errAck)));

            session.close();
        }
    }

    private void handleInitPacket(WebSocketSession session, TrainInitPacket packet) throws IOException {
        if (sessionDataMap.containsKey(session.getId()))
            throw new RuntimeException("Cannot send train Init packet more than once.");

        // Check error with BlockIntelliSense.
        var errors = arkManager.getModelErrors(packet.getProject(), packet.getCodeLang());
        if (!errors.modelErrorList.isEmpty()) {
            var blockErrAck = TrainBlockErrorAckPacket.fromModelErrors(errors);
            session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(blockErrAck)));

            session.close();
            return;
        }

        // Generate the train code.
        var code = arkManager.getTrainModelCode(packet.getProject(), packet.getCodeLang());
        if (code == null)
            throw new RuntimeException("The train code cannot be generated from the data.");

        // Generate the client code.
        var clientCode = arkManager.getClientModelCode(packet.getProject(), packet.getCodeLang());
        if (clientCode == null)
            throw new RuntimeException("The client code cannot be generated from the data.");

        // Init ContainerRunner.
        var runner = new ContainerRunner(
                UUID.randomUUID(),
                fileManager,
                appProps.getDocker().getImages().getAiTrainImage(),
                code.getCode(),
                getDatasetPaths(packet.getProject()),
                true
        );
        runner.init();

        // Init the UNIX socket for container communication.
        var serverChannel = unixSocketManager.init(runner.getRunId());

        // Init session data
        var sessionData = new WebSocketTrainSessionData(System.currentTimeMillis(), runner);
        sessionDataMap.put(session.getId(), sessionData);

        sessionData.setClientCode(clientCode);
        sessionData.setCode(packet.getProject());
        sessionData.setCodeLang(packet.getCodeLang());

        // Run the code.
        var runTask = CompletableFuture.supplyAsync(() -> {
            try {
                return runner.run();
            } catch (Exception ex) {
                var errAck = TrainRuntimeErrorAckPacket.builder()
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
        var sockTask = CompletableFuture.runAsync(new InTrainSocketRunnable(
                unixSocketManager,
                jsonMapper,
                runner.getRunId(),
                session,
                sessionData,
                100
        ));
        sessionData.setRunSockTask(sockTask);

        // The handler to check the train is completed.
        CompletableFuture.allOf(runTask, sockTask).thenAccept((result) -> {
            log.info("The websocket train connection({}) tasks are completed!", session.getRemoteAddress());

            sessionData.setTrainCompleted(true);
        });

        log.info("The client({}) websocket train connection is initialized.", session.getRemoteAddress());
    }

    private void handleTestInitPacket(WebSocketSession session, TrainTestInitPacket packet) throws IOException {
        var prevSessionData = sessionDataMap.get(session.getId());
        if (prevSessionData == null)
            throw new RuntimeException("Cannot send TestInit packet before the session initialized.");

        // Generate train test code.
        var code = arkManager.getModelResultCode(prevSessionData.getCode(), prevSessionData.getCodeLang());

        // Init ContainerRunner.
        var runner = new ContainerRunner(
                prevSessionData.getRunner().getRunId(),
                fileManager,
                appProps.getDocker().getImages().getAiTrainTestImage(),
                code.getCode(),
                getDatasetPaths(prevSessionData.getCode()),
                true
        );
        runner.init();

        // Init new UNIX socket for container communication.
        var serverChannel = unixSocketManager.init(runner.getRunId());

        // Init new session data
        var sessionData = new WebSocketTrainSessionData(System.currentTimeMillis(), runner);
        sessionDataMap.put(session.getId(), sessionData);

        // Run the code.
        var runTask = CompletableFuture.supplyAsync(() -> {
            try {
                return runner.run();
            } catch (Exception ex) {
                var errAck = TrainRuntimeErrorAckPacket.builder()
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
        var sockTask = CompletableFuture.runAsync(new InTrainTestSocketRunnable(
                unixSocketManager,
                jsonMapper,
                runner.getRunId(),
                session,
                sessionData
        ));
        sessionData.setRunSockTask(sockTask);

        // The handler to check the train test is completed.
        CompletableFuture.allOf(runTask, sockTask).thenAccept((result) -> {
            log.info("The websocket train test connection({}) tasks are completed!", session.getRemoteAddress());
        });

        log.info("The client({}) websocket train test connection is initialized.", session.getRemoteAddress());
    }

    private Map<Integer, Path> getDatasetPaths(ModelConfig model) {
        var datasetPaths = new HashMap<Integer, Path>();
        for (var input : model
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
        return datasetPaths;
    }
}
