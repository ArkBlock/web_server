package net.bit41.blockpreprocessor.basicpreprocesser;

public class Cifar100Preprocesser extends Preprocesser {
	public Cifar100Preprocesser(){
		preprocessing();
	}

	@Override
	void preprocessing() {
		super.importCode = """
				from keras.datasets import cifar100
				""";
		super.workCode = """				
				(train_data, train_label), (test_data , test_label) = cifar100.load_data()
				
				input_layer = layers.Input(shape=(32,32,3))
				""";
	}
}
