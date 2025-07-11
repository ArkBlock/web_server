package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public abstract class CodeGenerator {
	protected BlockCode code;
	public abstract BlockCode getCode();
}
