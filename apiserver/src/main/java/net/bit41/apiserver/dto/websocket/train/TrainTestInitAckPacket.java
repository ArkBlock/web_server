package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestInitAckPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestInitAck;
    }
}
