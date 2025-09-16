package net.bit41.arkmanager;

import com.fasterxml.jackson.core.JsonProcessingException;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.*;
import net.bit41.blockintellisense.ErrorManager;
import net.bit41.blockintellisense.ModelErrors;
import net.bit41.blockdata.modelcode.ModelCode;
import net.bit41.blockoptimizer.OptmManager;
import net.bit41.codegenerator.ModelCodeGenerator;
import net.bit41.blockpreprocessor.DataBlockPreprocesserManager;

import java.util.List;
import java.util.Objects;

public class ArkManager {

	public ModelCode getClientModelCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {

		var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst());
		var modelCodeGenerator = new ModelCodeGenerator(modelConfig);

		BlockCode preprocessCode = dataBlockPreprocesserManager.getPrepeocessCode();
		List<String> codes = modelCodeGenerator.modelCreateCodes(true);

        return createModelCode(preprocessCode, codes, 4);
	}
	public ModelCode getTrainModelCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {

		var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst());
		var modelCodeGenerator = new ModelCodeGenerator(modelConfig);

		BlockCode preprocessCode = dataBlockPreprocesserManager.getPrepeocessCode();
		List<String> codes = modelCodeGenerator.modelCreateCodes(false);

        return createModelCode(preprocessCode, codes, 4);
	}
	public ModelCode getOptimizerCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException{
		var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst());
		var optmManager = new OptmManager(modelConfig , codeLang);

		List<BlockCode> codes = optmManager.createCodes(dataBlockPreprocesserManager.getPrepeocessCode());
		BlockCode optmCode = new BlockCode();
		optmCode.importCode = "";
		optmCode.workCode = "";
		for(BlockCode code : codes) {
			optmCode.importCode += code.importCode;
			optmCode.workCode += code.workCode;
		}
		return new ModelCode(optmCode.toString(), codeLang);
	}
    public ModelCode getModelResultCode(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {

        var dataBlockPreprocesserManager = new DataBlockPreprocesserManager(modelConfig.inputs.getFirst());
        var modelCodeGenerator = new ModelCodeGenerator(modelConfig);

        BlockCode preprocessCode = dataBlockPreprocesserManager.getPrepeocessCode();
        List<String> codes = modelCodeGenerator.resultCodeGenerator();

        return createModelCode(preprocessCode,codes, 1);
    }
	public ModelErrors getModelErrors(ModelConfig modelConfig , CodeLang codeLang) throws JsonProcessingException {
		var errorManager = new ErrorManager(modelConfig, getClientModelCode(modelConfig, codeLang).getCode());
		return errorManager.errorCheck();
	}

    private ModelCode createModelCode(BlockCode preprocessCode, List<String> codes, int preprocessWorkCodeIdx) throws JsonProcessingException {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(preprocessCode.importCode);
        for(String code : codes){
            if(Objects.equals(code, codes.get(preprocessWorkCodeIdx))){
                stringBuilder.append(preprocessCode.workCode);
            }
            stringBuilder.append(code);
        }
        return new ModelCode(stringBuilder.toString(),CodeLang.Keras);
    }
}
