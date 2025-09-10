package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestProgressAckPacket implements TrainPacket {
    private List<String> images;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestProgressAck;
    }
}
