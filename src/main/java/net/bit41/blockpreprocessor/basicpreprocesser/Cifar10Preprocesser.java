package net.bit41.blockpreprocessor.basicpreprocesser;

public class Cifar10Preprocesser extends Preprocesser {
	public Cifar10Preprocesser(){
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.importCode = """
				from keras.datasets import cifar10
				""";
		super.workCode = """				
				(train_data, train_label), (test_data , test_label) = cifar10.load_data()
				
				input_layer = layers.Input(shape=(32,32,3))
				""";
	}
}
