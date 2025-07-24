package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainRuntimeErrorAckPacket implements TrainPacket {
    private String message;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.RuntimeErrorAck;
    }
}
