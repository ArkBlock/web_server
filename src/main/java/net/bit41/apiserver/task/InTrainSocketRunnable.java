package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.WebSocketSessionData;
import net.bit41.apiserver.dto.internal.*;
import net.bit41.apiserver.dto.websocket.TrainEndAckPacket;
import net.bit41.apiserver.dto.websocket.TrainPacket;
import net.bit41.apiserver.dto.websocket.TrainPacketId;
import net.bit41.apiserver.dto.websocket.TrainProgressAckPacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.util.Arrays;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class InTrainSocketRunnable implements Runnable {

    private final UnixSocketManager unixSocketManager;
    private final ObjectMapper mapper;

    private final UUID runId;
    private final WebSocketSession session;
    private final WebSocketSessionData sessionData;
    private final long progressMinInterval;

    private long lastProgressSendTime = -1;

    private int epoch = 1;
    private int totalEpochs;
    private Integer[] batches;
    private int totalBatches;
    private Integer[] epochTotalDurations;
    private Integer[] batchPerDuration;
    private Float[] loss;
    private Float[] acc;
    private Float[] valLoss;
    private Float[] valAcc;

    @Override
    public void run() {
        try (SocketChannel sock = unixSocketManager.accept(runId)) {
            sockLoop:
            while (session.isOpen()) {
                var rawPacket = unixSocketManager.readInternalRunPacket(sock);
                if (rawPacket == null)
                    break;

                var inPacket = mapper.readValue(rawPacket, InTrainPacket.class);
                log.debug("The internal run packet is received: {}", inPacket);

                switch (inPacket.getId()) {
                    case ProgressInit -> handleInProgressInitPacket(session, (InTrainProgressInitPacket) inPacket);
                    case ProgressBatch -> handleInProgressBatchPacket(session, (InTrainProgressBatchPacket) inPacket);
                    case ProgressEpoch -> handleInProgressEpochPacket(session, (InTrainProgressEpochPacket) inPacket);
                    case End -> {
                        handleInEndPacket(session, (InTrainEndPacket) inPacket);
                        // Close the socket.
                        break sockLoop;
                    }
                }
            }
        } catch (Exception ex) {
            log.error("The error is occurred in the internal socket!", ex);
        } finally {
            unixSocketManager.close(runId);
        }
    }

    private void handleInProgressInitPacket(WebSocketSession session, InTrainProgressInitPacket packet) throws IOException {
        totalEpochs = packet.getTotalEpochs();
        epochTotalDurations = new Integer[totalEpochs];
        batchPerDuration = new Integer[totalEpochs];
        batches = new Integer[totalEpochs];
        totalBatches = packet.getTotalBatches();
        loss = new Float[totalEpochs];
        acc = new Float[totalEpochs];
        valLoss = new Float[totalEpochs];
        valAcc = new Float[totalEpochs];
    }

    private void handleInProgressBatchPacket(WebSocketSession session, InTrainProgressBatchPacket packet) throws IOException {
        batches[epoch - 1] = packet.getBatch();
        epochTotalDurations[epoch - 1] = packet.getEpochTotalDuration();
        batchPerDuration[epoch - 1] = packet.getBatchPerDuration();
        loss[epoch - 1] = packet.getLoss();
        acc[epoch - 1] = packet.getAcc();

        var wsPacket = TrainProgressAckPacket.builder()
                .epoch(epoch)
                .totalEpochs(totalEpochs)
                .batches(Arrays.asList(batches))
                .totalBatches(totalBatches)
                .epochTotalDurations(Arrays.asList(epochTotalDurations))
                .batchPerDurations(Arrays.asList(batchPerDuration))
                .loss(Arrays.asList(loss))
                .acc(Arrays.asList(acc))
                .valLoss(Arrays.asList(valLoss))
                .valAcc(Arrays.asList(valAcc))
                .build();

        sendWebSocketProgressPacket(session, wsPacket);
    }

    private void handleInProgressEpochPacket(WebSocketSession session, InTrainProgressEpochPacket packet) throws IOException {
        epoch = packet.getEpoch();
        valLoss[epoch - 1] = packet.getValLoss();
        valAcc[epoch - 1] = packet.getValAcc();

        var wsPacket = TrainProgressAckPacket.builder()
                .epoch(epoch)
                .totalEpochs(totalEpochs)
                .batches(Arrays.asList(batches))
                .totalBatches(totalBatches)
                .epochTotalDurations(Arrays.asList(epochTotalDurations))
                .batchPerDurations(Arrays.asList(batchPerDuration))
                .loss(Arrays.asList(loss))
                .acc(Arrays.asList(acc))
                .valLoss(Arrays.asList(valLoss))
                .valAcc(Arrays.asList(valAcc))
                .build();

        sendWebSocketProgressPacket(session, wsPacket);
    }

    private void handleInEndPacket(WebSocketSession session, InTrainEndPacket packet) throws IOException {
        var wsPacket = TrainEndAckPacket.builder()
                .duration(System.currentTimeMillis() - sessionData.getStartTime())

                .loss(packet.getLoss())
                .acc(packet.getAcc())
                .valLoss(packet.getValLoss())
                .valAcc(packet.getValAcc())

                .build();

        sendWebSocketPacket(session, wsPacket);
    }

    private void sendWebSocketPacket(WebSocketSession session, TrainPacket packet) throws IOException {
        if (!session.isOpen())
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
    }

    private void sendWebSocketProgressPacket(WebSocketSession session, TrainProgressAckPacket packet) throws IOException {
        if (!session.isOpen())
            return;

        if (lastProgressSendTime > 0 && !packet.isLastBatch() && System.currentTimeMillis() - lastProgressSendTime < progressMinInterval)
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
        lastProgressSendTime = System.currentTimeMillis();
    }
}
