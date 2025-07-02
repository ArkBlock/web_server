package net.bit41.blockintellisense.modelerrorv2.modelerror;

import net.bit41.blockintellisense.modelerrorv2.ModelErrorType;

public class DimensionError extends ModelError{
	public int outputTensor;
	public int inputTensor;

	public DimensionError(int blockid , int outputTensor , int inputTensor , String msg){
		super(ModelErrorType.DimensionError , blockid , msg);
		this.outputTensor = outputTensor;
		this.inputTensor = inputTensor;
	}
}
