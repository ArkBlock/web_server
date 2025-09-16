package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestEndAckPacket implements TrainPacket {
    private long duration;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestEndAck;
    }
}
