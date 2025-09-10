package net.bit41.apiserver.dto.websocket.train;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
