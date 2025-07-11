package net.bit41.codegenerator;

//======================================================
import java.util.ArrayList;

import net.bit41.codegenerator.codegenerator.*;
import net.bit41.blockdata.*;
import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
//======================================================

public class ModelCodeGenerator {

	private ArrayList<CodeGenerator> codes;
	private ModelConfig modelConfig;
	//------------------------------------------------------
	public void modelCodeGenerator(ModelConfig modelConfig) throws JsonProcessingException {
		this.codes = new ArrayList<>();
		this.modelConfig = modelConfig;
		createCodes();
	}
	private void createCodes(){
		codes.add(new BasicCodeGenerator());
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
