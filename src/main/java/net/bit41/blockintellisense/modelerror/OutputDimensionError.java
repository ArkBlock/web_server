package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;

public class OutputDimensionError extends ModelError{

    public OutputDimensionError(int blockid, int line, String msg) {
        super(ModelErrorType.OutputDimensionError, blockid, line, msg);
    }
}
