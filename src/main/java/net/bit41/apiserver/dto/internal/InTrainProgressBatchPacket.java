package net.bit41.apiserver.dto.internal;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressBatchPacket implements InTrainPacket {
    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.ProgressBatch;
    }

    private int batch;
    private int totalBatches;
    private int epochTotalDuration;
    private List<Integer> batchPerDurations;
    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;
}
