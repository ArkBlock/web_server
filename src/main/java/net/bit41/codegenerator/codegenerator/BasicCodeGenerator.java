package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public class BasicCodeGenerator extends CodeGenerator {
	//....
	//----------------------------------------
	public BasicCodeGenerator(){
		createBasicCode();
	}
	//----------------------------------------
	@Override
	public BlockCode getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createBasicCode(){
		super.code.importCode = """
				from keras.models import Model
				from keras import layers
				""";
		super.code.workCode = """
				sender = ApiSender()
				""";
	}
}
