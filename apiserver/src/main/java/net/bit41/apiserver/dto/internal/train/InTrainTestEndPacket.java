package net.bit41.apiserver.dto.internal.train;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
@Builder
@Getter
@ToString
public class InTrainTestEndPacket implements InTrainPacket {
    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.TestEnd;
    }
}
