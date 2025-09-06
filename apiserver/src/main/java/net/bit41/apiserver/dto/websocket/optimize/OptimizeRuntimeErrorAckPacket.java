package net.bit41.apiserver.dto.websocket.optimize;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeRuntimeErrorAckPacket implements OptimizePacket {
    private String message;

    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.RuntimeErrorAck;
    }
}
