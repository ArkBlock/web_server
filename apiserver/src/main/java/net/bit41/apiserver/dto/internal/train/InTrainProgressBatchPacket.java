package net.bit41.apiserver.dto.internal.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressBatchPacket implements InTrainPacket {
    private int batch;
    private int totalBatches;
    private int epochTotalDuration;
    private int batchPerDuration;
    private float loss;
    private float acc;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.ProgressBatch;
    }
}
