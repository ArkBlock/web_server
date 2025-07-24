package net.bit41.apiserver.dto.internal.optimize;

import lombok.*;

@NoArgsConstructor
@Builder
@Getter
@ToString
public class InOptimizeInitPacket implements InOptimizePacket {
    @Override
    public InOptimizePacketId getId() {
        return InOptimizePacketId.Init;
    }
}
