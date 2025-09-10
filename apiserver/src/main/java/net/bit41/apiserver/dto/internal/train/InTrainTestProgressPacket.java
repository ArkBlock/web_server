package net.bit41.apiserver.dto.internal.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainTestProgressPacket implements InTrainPacket {
    private List<String> images;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.TestProgress;
    }
}
