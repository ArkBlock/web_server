package net.bit41.apiserver.dto.websocket.optimize;

import lombok.*;
import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeInitPacket implements OptimizePacket {
    private CodeLang codeLang;
    private ModelConfig project;

    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.Init;
    }
}
