package net.bit41.apiserver.dto.sse.optimize;

import lombok.*;

@NoArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeInitAckPacket implements OptimizePacket {
    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.InitAck;
    }
}
