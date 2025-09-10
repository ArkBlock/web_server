package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestEndAckPacket implements TrainPacket {
    private long duration;
    private List<Float> result;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestEndAck;
    }
}
