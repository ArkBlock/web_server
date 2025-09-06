package net.bit41.blockpreprocessor.basicpreprocesser;

public class FashionMnistPreprocesser extends Preprocesser{

	public FashionMnistPreprocesser(){
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.blockCode.importCode = """
				from keras.datasets import fashion_mnist
				""";
		super.blockCode.workCode = """				
				(train_data, train_label), (test_data , test_label) = fashion_mnist.load_data()
				
				input_layer = layers.Input(shape=(28,28,1))
				""";
	}
}
