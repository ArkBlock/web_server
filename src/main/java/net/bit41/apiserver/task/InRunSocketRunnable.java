package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.WebSocketSessionData;
import net.bit41.apiserver.dto.internal.InRunEndPacket;
import net.bit41.apiserver.dto.internal.InRunPacket;
import net.bit41.apiserver.dto.websocket.RunEndAckPacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class InRunSocketRunnable implements Runnable {

    private final UnixSocketManager unixSocketManager;
    private final ObjectMapper mapper;

    private final UUID runId;
    private final WebSocketSession session;
    private final WebSocketSessionData sessionData;

    @Override
    public void run() {
        try {
            var sock = unixSocketManager.accept(runId);

            sockLoop : while (session.isOpen()) {
                var rawPacket = unixSocketManager.readInternalRunPacket(sock);
                if (rawPacket == null)
                    break;

                var inPacket = mapper.readValue(rawPacket, InRunPacket.class);
                log.debug("The internal run packet is received: {}", inPacket);

                switch (inPacket.getId()) {
                    case End -> {
                        handleInEndPacket(session, (InRunEndPacket) inPacket);
                        break sockLoop;
                    }
                }
            }

            sock.close();
        } catch (IOException ex) {
            log.error("The error is occurred in the internal socket: {}", ex.getMessage());
        } finally {
            unixSocketManager.close(runId);
        }
    }

    private void handleInEndPacket(WebSocketSession session, InRunEndPacket packet) throws IOException {
        var endAckPacket = RunEndAckPacket.builder()
                .runTime(System.currentTimeMillis() - sessionData.getStartTime())
                .loss(packet.getLoss())
                .acc(packet.getAcc())
                .valLoss(packet.getValLoss())
                .valAcc(packet.getValAcc())
                .build();
        session.sendMessage(new TextMessage(mapper.writeValueAsString(endAckPacket)));
    }
}
