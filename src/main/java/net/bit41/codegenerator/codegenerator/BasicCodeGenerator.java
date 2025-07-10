package net.bit41.codegenerator.codegenerator;

public class BasicCodeGenerator extends CodeGenerator {
	//....
	//----------------------------------------
	public BasicCodeGenerator(){
		createBasicCode();
	}
	//----------------------------------------
	@Override
	public String getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createBasicCode(){
		 super.code = """
				from keras.models import Model
				from keras import layers
				from sklearn.model_selection import train_test_split
				from modules.api_sender import ApiSender
				from modules.callback import ProgressCallback
				
				sender = ApiSender()
				
				""";
	}
}
