package net.bit41.apiserver.dto.internal.optimize;

import lombok.*;
import net.bit41.blockdata.modeldto.ModelConfig;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class InOptimizeEndPacket implements InOptimizePacket {
    private ModelConfig project;

    @Override
    public InOptimizePacketId getId() {
        return InOptimizePacketId.End;
    }
}
