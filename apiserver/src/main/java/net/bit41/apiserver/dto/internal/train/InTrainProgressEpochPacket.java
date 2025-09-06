package net.bit41.apiserver.dto.internal.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainProgressEpochPacket implements InTrainPacket {
    private int epoch;
    private int totalEpochs;
    private Float valLoss;
    private Float valAcc;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.ProgressEpoch;
    }
}
