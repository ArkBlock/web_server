package net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser;

public class MnistPreprocesser extends Preprocesser {

	public MnistPreprocesser(){
		preprocessing();
	}
	public String getPreprocess(){
		return super.code;
	}

	@Override
	void preprocessing() {
		super.code = """
				from keras.datasets import mnist
				
				(train_data, train_label), (test_data , test_label) = mnist.load_data()
				
				train_data = train_data.reshape(60000,28*28).astype("flout32")
				test_data = test_data.reshape(10000,28*28).astype("flout32")
				
				input_layer = layers.Input(shape=(784,))
				""";
	}
}
