package net.bit41.apiserver.dto.global;

import net.bit41.blockintellisense.ModelErrorType;
import net.bit41.blockintellisense.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerror.TensorMergeError;
import net.bit41.blockintellisense.modelerror.ValueError;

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
            case TensorMergeError e:
                break;
            case ValueError e:
                break;
            default:
                throw new IllegalStateException("Unexpected ModelError type: " + error);
        }

        return new TrainBlockErrorResponse(error.type, error.blockId, error.line, error.message, data);
    }
}
