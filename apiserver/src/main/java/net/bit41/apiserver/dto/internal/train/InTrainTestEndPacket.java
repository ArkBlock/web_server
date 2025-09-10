package net.bit41.apiserver.dto.internal.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainTestEndPacket implements InTrainPacket {
    private List<Float> result;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.TestEnd;
    }
}
