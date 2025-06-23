package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.WebSocketSessionData;
import net.bit41.apiserver.dto.internal.InTrainEndPacket;
import net.bit41.apiserver.dto.internal.InTrainPacket;
import net.bit41.apiserver.dto.internal.InTrainProgressPacket;
import net.bit41.apiserver.dto.websocket.TrainEndAckPacket;
import net.bit41.apiserver.dto.websocket.TrainProgressAckPacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class InTrainSocketRunnable implements Runnable {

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

                var inPacket = mapper.readValue(rawPacket, InTrainPacket.class);
                log.debug("The internal run packet is received: {}", inPacket);

                switch (inPacket.getId()) {
                    case Progress -> handleInProgressPacket(session, (InTrainProgressPacket) inPacket);
                    case End -> {
                        handleInEndPacket(session, (InTrainEndPacket) inPacket);
                        // Close the socket.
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

    private void handleInProgressPacket(WebSocketSession session, InTrainProgressPacket packet) throws IOException {
        var wsPacket = TrainProgressAckPacket.builder()
                .epochs(packet.getEpochs())
                .totalEpochs(packet.getTotalEpochs())
                .batches(packet.getBatches())
                .totalBatches(packet.getTotalBatches())
                .epochTotalDurations(packet.getEpochTotalDurations())
                .batchPerDurations(packet.getBatchPerDurations())
                .loss(packet.getLoss())
                .acc(packet.getAcc())
                .valLoss(packet.getValLoss())
                .valAcc(packet.getValAcc())
                .build();

        session.sendMessage(new TextMessage(mapper.writeValueAsString(wsPacket)));
    }

    private void handleInEndPacket(WebSocketSession session, InTrainEndPacket packet) throws IOException {
        var wsPacket = TrainEndAckPacket.builder()
                .duration(System.currentTimeMillis() - sessionData.getStartTime())

                .loss(packet.getLoss())
                .acc(packet.getAcc())
                .valLoss(packet.getValLoss())
                .valAcc(packet.getValAcc())

                .build();

        session.sendMessage(new TextMessage(mapper.writeValueAsString(wsPacket)));
    }
}
