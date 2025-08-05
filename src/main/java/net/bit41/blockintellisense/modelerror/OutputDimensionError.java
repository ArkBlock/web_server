package net.bit41.blockintellisense.modelerror;

import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockintellisense.ModelErrorType;

import java.util.List;

public class OutputDimensionError extends ModelError{

    public OutputDimensionError(int blockid, int line, String msg) {
        super(ModelErrorType.OutputDimensionError, blockid, line, msg);
    }
}
