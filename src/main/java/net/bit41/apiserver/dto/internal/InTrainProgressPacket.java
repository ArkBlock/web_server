package net.bit41.apiserver.dto.internal;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressPacket implements InTrainPacket {
    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.Progress;
    }

    private int epochs;
    private int totalEpochs;
    private List<Integer> batches;
    private int totalBatches;
    private List<Integer> epochTotalDurations;
    private List<Integer> batchPerDurations;
    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;
}
