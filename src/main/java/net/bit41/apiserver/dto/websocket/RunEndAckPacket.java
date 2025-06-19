package net.bit41.apiserver.dto.websocket;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class RunEndAckPacket implements BaseRunPacket {
    private int exit;
    private String out;
    private String err;

    @Override
    public RunPacketId getId() {
        return RunPacketId.EndAck;
    }
}
