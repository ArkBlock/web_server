package net.bit41.apiserver.dto.websocket.train;

import lombok.*;
import net.bit41.apiserver.dto.global.TrainBlockErrorResponse;
import net.bit41.blockintellisense.ModelErrors;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainBlockErrorAckPacket implements TrainPacket {
    private List<TrainBlockErrorResponse> errors;

    public static TrainBlockErrorAckPacket fromModelErrors(ModelErrors errors) {
        var errs = errors.modelErrorList
                .stream()
                .map(TrainBlockErrorResponse::fromModelError)
                .toList();

        return TrainBlockErrorAckPacket.builder()
                .errors(errs)
                .build();
    }

    @Override
    public TrainPacketId getId() {
        return TrainPacketId.BlockErrorAck;
    }
}
