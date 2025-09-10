package net.bit41.apiserver.dto.websocket.train;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainTestInitPacket implements TrainPacket {
    private String image;

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.TestInit;
    }
}
