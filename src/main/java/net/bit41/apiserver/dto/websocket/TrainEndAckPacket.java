package net.bit41.apiserver.dto.websocket;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainEndAckPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.EndAck;
    }

    private long duration;

    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;
}
