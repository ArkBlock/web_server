package net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser;

import net.bit41.blockpreprocessor.datablockpreprocesser.PreprocessCode;

public class FashionMnistPreprocesser extends Preprocesser{

	public FashionMnistPreprocesser(){
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.importCode = """
				from keras.datasets import fashion_mnist\n
				""";
		super.mainCode = """				
				(train_data, train_label), (test_data , test_label) = mnist.load_data()
				
				train_data = train_data.reshape(60000,28*28).astype("float32")
				test_data = test_data.reshape(10000,28*28).astype("float32")
				
				input_layer = layers.Input(shape=(784,))\n
				""";
	}
}
