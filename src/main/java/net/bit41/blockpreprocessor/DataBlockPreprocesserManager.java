package net.bit41.blockpreprocessor;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockpreprocessor.basicpreprocesser.Cifar10Preprocesser;
import net.bit41.blockpreprocessor.basicpreprocesser.CustomPreprocessor;
import net.bit41.blockpreprocessor.basicpreprocesser.FashionMnistPreprocesser;
import net.bit41.blockpreprocessor.basicpreprocesser.MnistPreprocesser;

import net.bit41.blockdata.InputType;

public class DataBlockPreprocesserManager {

	private BlockCode preprocessCode;
	public DataBlockPreprocesserManager(InputConfig inputConfig){
		Preprocessing(inputConfig);
	}

	public BlockCode getPrepeocessCode(){
		return preprocessCode;
	}

	//===========================================
	private void Preprocessing(InputConfig inputConfig){
		switch (inputConfig.type){
			case InputType.Mnist -> MnistPreprocessing();
			case InputType.FashionMnist -> FashionMnistPreprocessing();
			case InputType.Cifar10 -> Cifar10Preprocessing();
			case InputType.Custom -> CustomPreprocessing(inputConfig.id);
		}
	}
	//===========================================
	private void MnistPreprocessing(){
		var Preprocesser = new MnistPreprocesser();
		preprocessCode = Preprocesser.getPrepeocessCode();
	}
	private void FashionMnistPreprocessing(){
		var Preprocesser = new FashionMnistPreprocesser();
		preprocessCode =  Preprocesser.getPrepeocessCode();
	}
	private void Cifar10Preprocessing(){
		var Preprocesser = new Cifar10Preprocesser();
		preprocessCode =  Preprocesser.getPrepeocessCode();
	}
	private void CustomPreprocessing(int id) {
		var preprocessor = new CustomPreprocessor(id);
		preprocessCode = preprocessor.getPrepeocessCode();
	}
}
