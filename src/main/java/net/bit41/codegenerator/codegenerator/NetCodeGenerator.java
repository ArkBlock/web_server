package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public class NetCodeGenerator extends CodeGenerator{
	//..........
	//----------------------------------------
	public NetCodeGenerator() {
		createNetCode();
	}
	//----------------------------------------
	@Override
	public BlockCode getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createNetCode(){
		super.code.importCode = """
				from modules.api_sender import ApiSender
				
				sender = ApiSender()
				""";
		super.code.workCode = """
				sender.send_end(loss , acc , val_loss , val_acc)
				sender.close()
				""";
	}
}
