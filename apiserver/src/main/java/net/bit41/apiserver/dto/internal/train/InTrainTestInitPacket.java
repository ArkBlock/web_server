package net.bit41.apiserver.dto.internal.train;

import lombok.*;

@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainTestInitPacket implements InTrainPacket {
    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.TestInit;
    }
}
