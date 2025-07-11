package net.bit41.blockpreprocessor.basicpreprocesser;

import net.bit41.blockdata.blockdata.BlockCode;

public abstract class Preprocesser {
	protected String importCode;
	protected String workCode;
	public BlockCode getPrepeocessCode(){
		BlockCode preprocessCode = new BlockCode();
		preprocessCode.importCode = importCode;
		preprocessCode.workCode = workCode;
		return preprocessCode;
	}
	abstract void preprocessing();
}
