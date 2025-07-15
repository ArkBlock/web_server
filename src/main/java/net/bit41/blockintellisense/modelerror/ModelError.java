package net.bit41.blockintellisense.modelerror;

import net.bit41.blockintellisense.ModelErrorType;

public class ModelError{
	public ModelErrorType type;
	public int blockId;
	public int line;
	public String message;

	public ModelError(ModelErrorType type , int blockid , int line, String msg){
		this.type = type;
		this.blockId = blockid;
		this.line = line;
		this.message = msg;
	}
}
