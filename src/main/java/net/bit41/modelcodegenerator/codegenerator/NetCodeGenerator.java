package net.bit41.modelcodegenerator.codegenerator;

public class NetCodeGenerator extends CodeGenerator{
	//..........
	//----------------------------------------
	public NetCodeGenerator() {
		createNetCode();
	}
	//----------------------------------------
	@Override
	public String getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createNetCode(){
		super.code= """
				sender = ApiSender()
				sender.send_end(loss , acc , val_loss , val_acc)
				sender.close()
				""";
	}
}
