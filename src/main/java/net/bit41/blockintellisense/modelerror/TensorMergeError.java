package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;

public class TensorMergeError extends ModelError{

	public TensorMergeError(int blockid, int line, String msg) {
		super(ModelErrorType.TensorMergeError, blockid, line, msg);
	}
}
