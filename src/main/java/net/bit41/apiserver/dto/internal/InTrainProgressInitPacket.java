package net.bit41.apiserver.dto.internal;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressInitPacket implements InTrainPacket {
    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.ProgressInit;
    }

    private int totalBatches;
    private int totalEpochs;
}
