package net.bit41.apiserver.dto.v1.train;

import net.bit41.apiserver.dto.global.TrainBlockErrorResponse;
import net.bit41.blockintellisense.modelerrorv2.ModelErrors;

import java.util.List;

public record TrainErrorResponse(
        List<TrainBlockErrorResponse> errors
) {
    public static TrainErrorResponse fromModelErrors(ModelErrors errors) {
        var errs = errors.modelErrorList
                .stream()
                .map(TrainBlockErrorResponse::fromModelError)
                .toList();

        return new TrainErrorResponse(errs);
    }
}
