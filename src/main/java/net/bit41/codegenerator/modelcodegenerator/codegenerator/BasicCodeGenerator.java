package net.bit41.codegenerator.modelcodegenerator.codegenerator;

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
				from keras.datasets import cifar10
				from keras import layers
				from sklearn.model_selection import train_test_split
				from modules.api_sender import ApiSender
				from modules.callback import ProgressCallback
				
				sender = ApiSender()
				
				(train_data, train_label), (test_data , test_label) = cifar10.load_data()
				
				input_layer = layers.Input(shape=(32,32,3))
				
				""";
	}
}
