package net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser;

import net.bit41.blockpreprocessor.datablockpreprocesser.PreprocessCode;

public abstract class Preprocesser {
	protected String importCode;
	protected String mainCode;
	public PreprocessCode getPrepeocessCode(){
		PreprocessCode preprocessCode = new PreprocessCode();
		preprocessCode.importCode = importCode;
		preprocessCode.mainCode = mainCode;
		return preprocessCode;
	}
	abstract void preprocessing();
}
