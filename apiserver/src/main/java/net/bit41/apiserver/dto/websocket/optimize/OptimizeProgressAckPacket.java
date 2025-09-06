package net.bit41.apiserver.dto.websocket.optimize;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeProgressAckPacket implements OptimizePacket {
    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.ProgressAck;
    }
}
