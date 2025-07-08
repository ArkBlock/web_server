package net.bit41.apiserver.dto.websocket;

import lombok.*;
import net.bit41.apiserver.dto.global.TrainBlockErrorResponse;
import net.bit41.blockintellisense.modelerrorv2.ModelErrors;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class TrainBlockErrorAckPacket implements TrainPacket {
    @Override
    public TrainPacketId getId() {
        return TrainPacketId.BlockErrorAck;
    }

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
}
