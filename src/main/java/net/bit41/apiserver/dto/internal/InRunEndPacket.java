package net.bit41.apiserver.dto.internal;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InRunEndPacket implements InRunPacket {
    @Override
    public InRunPacketId getId() {
        return InRunPacketId.End;
    }

    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;
}
