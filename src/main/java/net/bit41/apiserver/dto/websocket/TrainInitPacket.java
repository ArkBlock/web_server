package net.bit41.apiserver.dto.websocket;

import lombok.*;
import net.bit41.modelcodegenerator.CodeLang;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainInitPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.Init;
    }

    private CodeLang codeLang;
    private Object project;
}
