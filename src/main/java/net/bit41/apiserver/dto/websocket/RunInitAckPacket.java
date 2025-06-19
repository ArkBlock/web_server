package net.bit41.apiserver.dto.websocket;

import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class RunInitAckPacket implements BaseRunPacket {
    private UUID runId;

    @Override
    public RunPacketId getId() {
        return RunPacketId.InitAck;
    }
}
