package net.bit41.blockintellisense.modelerrorv2.modelerror;

import net.bit41.blockintellisense.modelerrorv2.ModelErrorType;

public class ModelError{
	public ModelErrorType type;
	public int blockId;
	public String message;

	public ModelError(ModelErrorType type , int blockid , String msg){
		this.type = type;
		this.blockId = blockid;
		this.message = msg;
	}
}
