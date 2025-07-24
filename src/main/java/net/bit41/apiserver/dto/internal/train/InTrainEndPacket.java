package net.bit41.apiserver.dto.internal.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InTrainEndPacket implements InTrainPacket {
    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;

    @Override
    public InTrainPacketId getId() {
        return InTrainPacketId.End;
    }
}
