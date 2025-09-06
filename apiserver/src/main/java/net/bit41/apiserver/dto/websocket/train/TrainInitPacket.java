package net.bit41.apiserver.dto.websocket.train;

import lombok.*;
import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainInitPacket implements TrainPacket {
    private CodeLang codeLang;
    private ModelConfig project;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.Init;
    }
}
