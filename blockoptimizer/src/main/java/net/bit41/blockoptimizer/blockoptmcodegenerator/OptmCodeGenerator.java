package net.bit41.blockoptimizer.blockoptmcodegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public abstract class OptmCodeGenerator {
	protected BlockCode code;
	public BlockCode getCode(){
		return code;
	}

	protected abstract void createCode();
}
