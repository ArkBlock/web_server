package net.bit41.apiserver.dto.websocket;

import lombok.*;
import net.bit41.codemaker.CodeLang;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class RunInitPacket implements BaseRunPacket {
    private CodeLang codeLang;
    private String code;

    @Override
    public RunPacketId getId() {
        return RunPacketId.Init;
    }
}
