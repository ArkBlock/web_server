package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainEndAckPacket implements TrainPacket {
    private long duration;
    private List<Float> loss;
    private List<Float> acc;
    private List<Float> valLoss;
    private List<Float> valAcc;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.EndAck;
    }
}
