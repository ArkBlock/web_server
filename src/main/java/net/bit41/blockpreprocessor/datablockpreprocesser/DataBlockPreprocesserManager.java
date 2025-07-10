package net.bit41.blockpreprocessor.datablockpreprocesser;

import net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser.Cifar10Preprocesser;
import net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser.FashionMnistPreprocesser;
import net.bit41.blockpreprocessor.datablockpreprocesser.basicpreprocesser.MnistPreprocesser;

public class DataBlockPreprocesserManager {
	PreprocessCode preprocessCode;
	public DataBlockPreprocesserManager(InputType inputType){
		Preprocessing(inputType);
	}

	public PreprocessCode getPrepeocessCode(){
		return preprocessCode;
	}

	private void Preprocessing(InputType inputType){
		switch (inputType){
			case InputType.Mnist -> MnistPreprocessing();
			case InputType.FashionMnist -> FashionMnistPreprocessing();
			case InputType.Cifar10 -> Cifar10Preprocessing();
		}
	}

	private void MnistPreprocessing(){
		MnistPreprocesser Preprocesser = new MnistPreprocesser();
		preprocessCode = Preprocesser.getPrepeocessCode();
	}

	private void FashionMnistPreprocessing(){
		FashionMnistPreprocesser Preprocesser = new FashionMnistPreprocesser();
		preprocessCode =  Preprocesser.getPrepeocessCode();
	}

	private void Cifar10Preprocessing(){
		Cifar10Preprocesser Preprocesser = new Cifar10Preprocesser();
		preprocessCode =  Preprocesser.getPrepeocessCode();
	}
}
