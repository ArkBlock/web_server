package net.bit41.blockpreprocessor.basicpreprocesser;

import net.bit41.blockdata.blockdata.BlockCode;

public abstract class Preprocesser {
	BlockCode blockCode;

	public Preprocesser(){
		blockCode = new BlockCode();
	}
	public BlockCode getPrepeocessCode(){
		return blockCode;
	}
	abstract void preprocessing();
}
