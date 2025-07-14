package net.bit41.apiserver.dto.global;

import net.bit41.blockintellisense.modelerrorv2.ModelErrorType;
import net.bit41.blockintellisense.modelerrorv2.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerrorv2.modelerror.ModelError;

import java.util.HashMap;
import java.util.Map;

public record TrainBlockErrorResponse(
        ModelErrorType type,
        int blockId,
        int line,
        String message,
        Map<String, Object> data
) {
    public static TrainBlockErrorResponse fromModelError(ModelError error) {
        var data = new HashMap<String, Object>();

        switch (error) {
            case DimensionError e:
                data.put("output_tensor", e.outputTensor);
                data.put("input_tensor", e.inputTensor);
                break;
            default:
                throw new IllegalStateException("Unexpected ModelError type: " + error);
        }

        return new TrainBlockErrorResponse(error.type, error.blockId, -1, error.message, data);
    }
}
