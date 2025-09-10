package net.bit41.apiserver.dto.internal.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainInitPacket implements InTrainPacket {
    private String summary;
    private String detailedSummary;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.Init;
    }
}
