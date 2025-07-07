package net.bit41.codegenerator.modelcodegenerator;

//======================================================
import java.util.ArrayList;

import net.bit41.codegenerator.modelcodegenerator.codegenerator.*;
import net.bit41.codegenerator.modelcodegenerator.modeldto.ModelConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
//======================================================

public class ModelCodeGenerator {

	private final ArrayList<CodeGenerator> codes = new ArrayList<>();
	private ModelConfig modelConfig;
	private CodeLang codeLang;
	//------------------------------------------------------
	public ModelCode modelCodeGenerator(String jsonData, CodeLang codeLang) throws JsonProcessingException {
		this.codeLang = codeLang;
		createModelConfig(jsonData);
		createCodes();
		return getModelCode();
	}

	private ModelCode getModelCode() {
		StringBuilder modelCode = new StringBuilder();
		for (var codeGenerator : codes) {
			modelCode.append(codeGenerator.getCode());
		}
		codes.clear();
		return new ModelCode(modelCode.toString(), codeLang);
	}

	private void createModelConfig(String jsonData) throws JsonProcessingException {
		ObjectMapper om = new ObjectMapper();
		this.modelConfig = om.readValue(jsonData, ModelConfig.class);
	}
	private void createCodes(){
		codes.add(new BasicCodeGenerator());
		//codes.add(new LayerCodeGenerator(modelConfig.layers.getFirst().type,
				//modelConfig.layers.getFirst().options , 0 , "input_layer"));
		codes.add(new LayerCodeGenerator(modelConfig.layers.getFirst().type,
				modelConfig.layers.getFirst().options, 0, " "));
		for(int i = 0; i < modelConfig.layers.size()-1; i++){
			codes.add(new LayerCodeGenerator(
					modelConfig.layers.get(i).type,
					modelConfig.layers.get(i).options, i, "data"));
		}
		codes.add(new LayerCodeGenerator(modelConfig.layers.getLast().type,
				modelConfig.layers.getLast().options, 0, "output_layer"));
		codes.add(new CompileCodeGenerator(
				modelConfig.compile.optimizer,
				modelConfig.compile.loss,
				modelConfig.compile.metrics));
		codes.add(new TrainCodeGenerator(modelConfig.fit.epochs,modelConfig.fit.batch_size));
		codes.add(new NetCodeGenerator());
	}
}
//======================================================
