package net.bit41.apiserver.dto.websocket.train;

import lombok.*;
import net.bit41.blockdata.CodeLang;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainInitAckPacket implements TrainPacket {
    private UUID runId;
    private CodeLang codeLang;
    private String code;
    private String summary;
    private String detailedSummary;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.InitAck;
    }
}
