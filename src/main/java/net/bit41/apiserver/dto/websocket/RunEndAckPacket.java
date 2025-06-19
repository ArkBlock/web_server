package net.bit41.apiserver.dto.websocket;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class RunEndAckPacket implements RunPacket {
    @Override
    public RunPacketId getId() {
        return RunPacketId.EndAck;
    }

    private long runTime;

    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;
}
