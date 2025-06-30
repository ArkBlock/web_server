package net.bit41.apiserver.dto.websocket;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainRuntimeErrorAckPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.RuntimeErrorAck;
    }

    private String message;
}
