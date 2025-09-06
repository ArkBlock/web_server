package net.bit41.apiserver.dto.internal.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressInitPacket implements InTrainPacket {
    private int totalBatches;
    private int totalEpochs;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.ProgressInit;
    }
}
