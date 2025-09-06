package net.bit41.apiserver.dto.v1.train;

import net.bit41.apiserver.dto.global.BlockErrorResponse;
import net.bit41.blockintellisense.ModelErrors;

import java.util.List;

public record TrainErrorResponse(
        List<BlockErrorResponse> errors
) {
    public static TrainErrorResponse fromModelErrors(ModelErrors errors) {
        var errs = errors.modelErrorList
                .stream()
                .map(BlockErrorResponse::fromModelError)
                .toList();

        return new TrainErrorResponse(errs);
    }
}
