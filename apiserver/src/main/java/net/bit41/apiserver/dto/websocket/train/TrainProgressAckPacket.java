package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainProgressAckPacket implements TrainPacket {
    private int epoch;
    private int totalEpochs;
    private int batch;
    private List<Integer> batches;
    private int totalBatches;
    private List<Integer> epochTotalDurations;
    private List<Integer> batchPerDurations;
    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.ProgressAck;
    }

    public boolean isLastBatch() {
        var lastBatch = batches.get(epoch - 1);
        return lastBatch != null && lastBatch >= totalBatches;
    }
}
