package net.bit41.apiserver.dto.websocket.optimize;

import lombok.*;
import net.bit41.apiserver.dto.global.BlockErrorResponse;
import net.bit41.blockintellisense.ModelErrors;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@ToString
public class OptimizeBlockErrorAckPacket implements OptimizePacket {
    private List<BlockErrorResponse> errors;

    public static OptimizeBlockErrorAckPacket fromModelErrors(ModelErrors errors) {
        var errs = errors.modelErrorList
                .stream()
                .map(BlockErrorResponse::fromModelError)
                .toList();

        return OptimizeBlockErrorAckPacket.builder()
                .errors(errs)
                .build();
    }

    @Override
    public OptimizePacketId getId() {
        return OptimizePacketId.BlockErrorAck;
    }
}
