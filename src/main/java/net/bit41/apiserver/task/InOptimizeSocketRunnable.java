package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.data.WebSocketOptimizeSessionData;
import net.bit41.apiserver.dto.internal.optimize.InOptimizeEndPacket;
import net.bit41.apiserver.dto.internal.optimize.InOptimizeInitPacket;
import net.bit41.apiserver.dto.internal.optimize.InOptimizePacket;
import net.bit41.apiserver.dto.websocket.optimize.OptimizeEndAckPacket;
import net.bit41.apiserver.dto.websocket.optimize.OptimizeInitAckPacket;
import net.bit41.apiserver.dto.websocket.optimize.OptimizePacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.UUID;

@Slf4j
public class InOptimizeSocketRunnable extends AbstractInSocketRunnable {

    private final WebSocketSession session;
    private final WebSocketOptimizeSessionData sessionData;

    public InOptimizeSocketRunnable(UnixSocketManager unixSocketManager, ObjectMapper mapper, UUID runId, WebSocketSession session, WebSocketOptimizeSessionData sessionData) {
        super(unixSocketManager, mapper, runId);

        this.session = session;
        this.sessionData = sessionData;
    }

    @Override
    protected boolean handleRawPacket(String rawPacket) throws IOException {
        var inPacket = mapper.readValue(rawPacket, InOptimizePacket.class);
        log.debug("The internal optimize packet is received: {}", inPacket);

        switch (inPacket.getId()) {
            case Init -> handleInInitPacket((InOptimizeInitPacket) inPacket);
            case End -> {
                handleInEndPacket((InOptimizeEndPacket) inPacket);
                // Close the socket.
                return false;
            }
        }

        return true;
    }

    private void handleInInitPacket(InOptimizeInitPacket packet) throws IOException {
        var wsPacket = OptimizeInitAckPacket.builder().build();

        sendWebSocketPacket(wsPacket);
    }

    private void handleInEndPacket(InOptimizeEndPacket packet) throws IOException {
        var wsPacket = OptimizeEndAckPacket.builder()
                .duration(System.currentTimeMillis() - sessionData.getStartTime())

                .project(packet.getProject())

                .build();

        sendWebSocketPacket(wsPacket);
    }

    private void sendWebSocketPacket(OptimizePacket packet) throws IOException {
        if (!isExternalSocketOpen())
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
    }

    @Override
    public boolean isExternalSocketOpen() {
        return session.isOpen();
    }
}
