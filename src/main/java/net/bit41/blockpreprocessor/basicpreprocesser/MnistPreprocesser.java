package net.bit41.blockpreprocessor.basicpreprocesser;

public class MnistPreprocesser extends Preprocesser {

	public MnistPreprocesser(){
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.blockCode.importCode = """
				from keras.datasets import mnist
				""";
		super.blockCode.workCode = """		
				(train_data, train_label), (test_data , test_label) = mnist.load_data()
				
				input_layer = layers.Input(shape=(28,28,1))
				""";
	}
}
