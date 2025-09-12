package net.bit41.apiserver.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.bit41.apiserver.controller.websocket.data.WebSocketTrainSessionData;
import net.bit41.apiserver.dto.internal.train.*;
import net.bit41.apiserver.dto.websocket.train.TrainEndAckPacket;
import net.bit41.apiserver.dto.websocket.train.TrainInitAckPacket;
import net.bit41.apiserver.dto.websocket.train.TrainPacket;
import net.bit41.apiserver.dto.websocket.train.TrainProgressAckPacket;
import net.bit41.apiserver.manager.UnixSocketManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
public class InTrainSocketRunnable extends AbstractInSocketRunnable {

    private final WebSocketSession session;
    private final WebSocketTrainSessionData sessionData;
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

    public InTrainSocketRunnable(UnixSocketManager unixSocketManager, ObjectMapper mapper, UUID runId, WebSocketSession session, WebSocketTrainSessionData sessionData, long progressMinInterval) {
        super(unixSocketManager, mapper, runId);

        this.session = session;
        this.sessionData = sessionData;
        this.progressMinInterval = progressMinInterval;
    }

    @Override
    protected boolean handleRawPacket(String rawPacket) throws IOException {
        var inPacket = mapper.readValue(rawPacket, InTrainPacket.class);
        log.debug("The internal train packet is received: {}", inPacket);

        switch (inPacket.getId()) {
            case Init -> handleInInitPacket((InTrainInitPacket) inPacket);
            case ProgressInit -> handleInProgressInitPacket((InTrainProgressInitPacket) inPacket);
            case ProgressBatch -> handleInProgressBatchPacket((InTrainProgressBatchPacket) inPacket);
            case ProgressEpoch -> handleInProgressEpochPacket((InTrainProgressEpochPacket) inPacket);
            case End -> {
                handleInEndPacket((InTrainEndPacket) inPacket);
                // Close the socket.
                return false;
            }
        }

        return true;
    }

    private void handleInInitPacket(InTrainInitPacket packet) throws IOException {
        var wsPacket = TrainInitAckPacket.builder()
                .runId(runId)
                .codeLang(sessionData.getClientCode().getCodeLang())
                .code(sessionData.getClientCode().getCode())
                .summary(packet.getSummary())
                .detailedSummary(packet.getDetailedSummary())

                .build();

        sendWebSocketPacket(wsPacket);
    }

    private void handleInProgressInitPacket(InTrainProgressInitPacket packet) throws IOException {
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

    private void handleInProgressBatchPacket(InTrainProgressBatchPacket packet) throws IOException {
        batches[epoch - 1] = packet.getBatch();
        epochTotalDurations[epoch - 1] = packet.getEpochTotalDuration();
        batchPerDuration[epoch - 1] = packet.getBatchPerDuration();
        loss[epoch - 1] = packet.getLoss();
        acc[epoch - 1] = packet.getAcc();

        var wsPacket = TrainProgressAckPacket.builder()
                .epoch(epoch)
                .totalEpochs(totalEpochs)
                .batch(packet.getBatch())
                .batches(Arrays.asList(batches))
                .totalBatches(totalBatches)
                .epochTotalDurations(Arrays.asList(epochTotalDurations))
                .batchPerDurations(Arrays.asList(batchPerDuration))
                .loss(Arrays.asList(loss))
                .acc(Arrays.asList(acc))
                .valLoss(Arrays.asList(valLoss))
                .valAcc(Arrays.asList(valAcc))
                .build();

        sendWebSocketProgressPacket(wsPacket);
    }

    private void handleInProgressEpochPacket(InTrainProgressEpochPacket packet) throws IOException {
        epoch = packet.getEpoch();
        valLoss[epoch - 1] = packet.getValLoss();
        valAcc[epoch - 1] = packet.getValAcc();

        var wsPacket = TrainProgressAckPacket.builder()
                .epoch(epoch)
                .totalEpochs(totalEpochs)
                .batch(-1)
                .batches(Arrays.asList(batches))
                .totalBatches(totalBatches)
                .epochTotalDurations(Arrays.asList(epochTotalDurations))
                .batchPerDurations(Arrays.asList(batchPerDuration))
                .loss(Arrays.asList(loss))
                .acc(Arrays.asList(acc))
                .valLoss(Arrays.asList(valLoss))
                .valAcc(Arrays.asList(valAcc))
                .build();

        sendWebSocketProgressPacket(wsPacket);
    }

    private void handleInEndPacket(InTrainEndPacket packet) throws IOException {
        var wsPacket = TrainEndAckPacket.builder()
                .duration(System.currentTimeMillis() - sessionData.getStartTime())

                .loss(packet.getLoss())
                .acc(packet.getAcc())
                .valLoss(packet.getValLoss())
                .valAcc(packet.getValAcc())

                .build();

        sendWebSocketPacket(wsPacket);
    }

    private void sendWebSocketPacket(TrainPacket packet) throws IOException {
        if (!isExternalSocketOpen())
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
    }

    private void sendWebSocketProgressPacket(TrainProgressAckPacket packet) throws IOException {
        if (!isExternalSocketOpen())
            return;

        if (lastProgressSendTime > 0 && !packet.isLastBatch() && System.currentTimeMillis() - lastProgressSendTime < progressMinInterval)
            return;

        session.sendMessage(new TextMessage(mapper.writeValueAsString(packet)));
        lastProgressSendTime = System.currentTimeMillis();
    }

    @Override
    public boolean isExternalSocketOpen() {
        return session.isOpen();
    }
}
