package net.bit41.blockpreprocessor;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockpreprocessor.basicpreprocesser.Cifar10Preprocesser;
import net.bit41.blockpreprocessor.basicpreprocesser.CustomPreprocessor;
import net.bit41.blockpreprocessor.basicpreprocesser.FashionMnistPreprocesser;
import net.bit41.blockpreprocessor.basicpreprocesser.MnistPreprocesser;

import net.bit41.blockdata.InputType;

public class DataBlockPreprocesserManager {

	private BlockCode preprocessCode;
	public DataBlockPreprocesserManager(InputType inputType){
		Preprocessing(inputType);
	}

	public BlockCode getPrepeocessCode(){
		return preprocessCode;
	}

	//===========================================
	private void Preprocessing(InputType inputType){
		switch (inputType){
			case InputType.Mnist -> MnistPreprocessing();
			case InputType.FashionMnist -> FashionMnistPreprocessing();
			case InputType.Cifar10 -> Cifar10Preprocessing();
			case InputType.Custom -> CustomPreprocessing();
		}
	}
	//===========================================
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
	private void CustomPreprocessing() {
		var preprocessor = new CustomPreprocessor();
		preprocessCode = preprocessor.getPrepeocessCode();
	}
}
