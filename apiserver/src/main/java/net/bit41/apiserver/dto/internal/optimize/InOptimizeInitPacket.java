package net.bit41.apiserver.dto.internal.optimize;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
