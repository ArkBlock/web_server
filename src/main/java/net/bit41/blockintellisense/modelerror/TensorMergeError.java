package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;

import java.util.List;

public class TensorMergeError extends ModelError{
	private final List<Integer> prevIds;

	public TensorMergeError(int blockid, List<Integer> prevIds, int line, String msg) {
		super(ModelErrorType.TensorMergeError, blockid, line, msg);
		this.prevIds = prevIds;
	}
}
