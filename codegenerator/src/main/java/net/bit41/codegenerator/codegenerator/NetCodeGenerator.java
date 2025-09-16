package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

public class NetCodeGenerator extends CodeGenerator{
	//..........
	//----------------------------------------
	public NetCodeGenerator(boolean isNet) {
		super.code = new BlockCode();
		createNetCode(isNet);
	}
	//----------------------------------------
	@Override
	public BlockCode getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createNetCode(boolean isNet){
		if(!isNet) {
			super.code.importCode = """
					from modules.train_api_sender import TrainApiSender
					
					sender = TrainApiSender()
					
					""";
			super.code.workCode = """
					model.save("/app/shared/model.keras")
					
					sender.send_end(loss , acc , val_loss , val_acc)
					sender.close()
					""";
		}
		else{
			super.code.importCode = "";
            super.code.workCode = "";
		}
	}
}
