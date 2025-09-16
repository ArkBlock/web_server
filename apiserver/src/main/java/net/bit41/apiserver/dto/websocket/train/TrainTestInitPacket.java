package net.bit41.apiserver.dto.websocket.train;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestInitPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestInit;
    }
}
