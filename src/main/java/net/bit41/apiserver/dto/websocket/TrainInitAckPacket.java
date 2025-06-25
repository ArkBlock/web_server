package net.bit41.apiserver.dto.websocket;

import lombok.*;
import net.bit41.modelcodegenerator.CodeLang;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainInitAckPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.InitAck;
    }

    private UUID runId;
    private CodeLang codeLang;
    private String code;
}
