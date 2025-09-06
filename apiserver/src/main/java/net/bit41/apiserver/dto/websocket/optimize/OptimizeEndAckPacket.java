package net.bit41.apiserver.dto.websocket.optimize;

import lombok.*;
import net.bit41.blockdata.modeldto.ModelConfig;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeEndAckPacket implements OptimizePacket {
    private long duration;
    private ModelConfig project;

    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.EndAck;
    }
}
