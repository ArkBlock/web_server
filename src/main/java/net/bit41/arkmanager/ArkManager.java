package net.bit41.arkmanager;

import com.fasterxml.jackson.core.JsonProcessingException;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.*;
import net.bit41.blockintellisense.ErrorManager;
import net.bit41.blockintellisense.ModelErrors;
import net.bit41.blockdata.modelcode.ModelCode;
import net.bit41.codegenerator.ModelCodeGenerator;
import net.bit41.blockpreprocessor.DataBlockPreprocesserManager;

import java.util.List;
import java.util.Objects;

class ModelOptimizer{

}

public class ArkManager {

	public ModelCode getClientModelCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {

		var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst().type);
		var modelCodeGenerator = new ModelCodeGenerator(modelConfig);

		BlockCode preprocessCode = dataBlockPreprocesserManager.getPrepeocessCode();
		List<String> codes = modelCodeGenerator.createCodes(true);

		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(preprocessCode.importCode);
		for(String code : codes){
			if(Objects.equals(code, codes.get(4))){
				stringBuilder.append(preprocessCode.workCode);
			}
			stringBuilder.append(code);
		}
		return new ModelCode(stringBuilder.toString(),CodeLang.Keras);
	}
	public ModelCode getTrainModelCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {

		var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst().type);
		var modelCodeGenerator = new ModelCodeGenerator(modelConfig);

		BlockCode preprocessCode = dataBlockPreprocesserManager.getPrepeocessCode();
		List<String> codes = modelCodeGenerator.createCodes(false);
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(preprocessCode.importCode);
		for(String code : codes){
			if(Objects.equals(code, codes.get(4))){
				stringBuilder.append(preprocessCode.workCode);
			}
			stringBuilder.append(code);
		}
		return new ModelCode(stringBuilder.toString(), CodeLang.Keras);
	}
	public ModelErrors getModelErrors(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {
		var errorManager = new ErrorManager(modelConfig);
		return errorManager.errorCheck();
	}
	public ModelOptimizer getModelOptimizer(ModelConfig modelConfig, CodeLang codeLang)throws JsonProcessingException{
		return new ModelOptimizer();
	}
}
