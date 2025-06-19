package net.bit41.apiserver.controller.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.dto.websocket.*;
import net.bit41.apiserver.manager.CodeRunner;
import net.bit41.apiserver.manager.FileManager;
import net.bit41.codemaker.CodeManager;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.testcontainers.containers.Container;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class WebSocketCodeRunHandler extends TextWebSocketHandler {

    private final CodeManager codeManager;
    private final FileManager fileManager;
    private final TaskExecutor taskExecutor;

    private final ObjectMapper mapper = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final Map<String, CompletableFuture<Container.ExecResult>> runners = new ConcurrentHashMap<>();

    public WebSocketCodeRunHandler(CodeManager codeManager, FileManager fileManager, TaskExecutor taskExecutor) {
        this.codeManager = codeManager;
        this.fileManager = fileManager;
        this.taskExecutor = taskExecutor;
    }

    @Override
    public void afterConnectionEstablished(@NotNull WebSocketSession session) throws Exception {
        log.info("WS Hello!");

        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(@NotNull WebSocketSession session, @NotNull CloseStatus status) throws Exception {
        sessions.remove(session);
        if (runners.containsKey(session.getId())) {
            runners.get(session.getId()).cancel(true);
            runners.remove(session.getId());
        }

        log.info("WS Good Bye!");
    }

    @Override
    protected void handleTextMessage(@NotNull WebSocketSession session, @NotNull TextMessage message) throws Exception {
        log.info("WS Message! {}", message);

        try {
            var packet = mapper.readValue(message.getPayload(), BaseRunPacket.class);
            log.info("Packet: {}", packet);

            // Check the session is initialized.
            if (packet.getId() != RunPacketId.Init && !runners.containsKey(session.getId())) {
                log.error("The first run packet must be Init not {}.", packet.getId());
                session.close();
                return;
            }

            switch (packet.getId()) {
                case Init -> handleInitPacket(session, (RunInitPacket) packet);

                default -> {
                    log.error("Invalid run packet(id = {}) is received.", packet.getId());
                    session.close();
                }
            }
        } catch (Exception ex) {
            log.error("Invalid run packet is received: {}", ex.getMessage());
            session.close();
        }
    }

    private void handleInitPacket(WebSocketSession session, RunInitPacket packet) throws IOException {
        var code = codeManager.createCodeData(packet.getCode(), packet.getCodeLang());
        if (code == null)
            throw new RuntimeException("The code cannot be generated from the data.");

        var runner = new CodeRunner(fileManager, code);
        runner.init();

        var ackPacket = RunInitAckPacket.builder()
                .runId(runner.getRunId())
                .build();
        session.sendMessage(new TextMessage(mapper.writeValueAsString(ackPacket)));

        // Run the code.
        var task = CompletableFuture.supplyAsync(runner::run, taskExecutor);
        runners.put(session.getId(), task);
        task.thenAccept((result) -> {
            log.info("The websocket run connection({}) is completed!", session.getRemoteAddress());

            try {
                var endAckPacket = RunEndAckPacket.builder()
                        .exit(result.getExitCode())
                        .out(result.getStdout())
                        .err(result.getStderr())
                        .build();
                session.sendMessage(new TextMessage(mapper.writeValueAsString(endAckPacket)));

                session.close();
            } catch (IOException e) {
                log.error("Cannot close the websocket run connection: {}", e.getMessage());
            }
        });

        log.info("The client({}) websocket run connection is initialized.", session.getRemoteAddress());
    }
}
