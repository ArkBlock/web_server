package net.bit41.codegenerator;

//======================================================
import java.util.ArrayList;
import java.util.List;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.CompileConfig;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.TrainConfig;
import net.bit41.codegenerator.codegenerator.*;
import net.bit41.blockdata.*;
import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
//======================================================

public class ModelCodeGenerator {

	private ModelConfig modelConfig;

	//------------------------------------------------------
	public ModelCodeGenerator(ModelConfig modelConfig) throws JsonProcessingException {
		this.modelConfig = modelConfig;
	}

	public List<String> createCodes(boolean isShowClient) {
		List<String> blockCodes = new ArrayList<>();

		CompileConfig compileConfig = modelConfig.compile;
		TrainConfig trainConfig = modelConfig.fit;

		NetCodeGenerator netCode
				= new NetCodeGenerator(isShowClient);
		CompileCodeGenerator compileCode
				= new CompileCodeGenerator(compileConfig.optimizer, compileConfig.loss, compileConfig.metrics);
		TrainCodeGenerator fitCode
				= new TrainCodeGenerator(trainConfig.epochs, trainConfig.batch_size, isShowClient);

		blockCodes.add(compileCode.getCode().importCode);
		blockCodes.add(fitCode.getCode().importCode);

		for(int i = 0; i < modelConfig.layers.size(); i++){
			LayerConfig LayerConfig = modelConfig.layers.get(i);
			LayerCodeGenerator layerCode
					= new LayerCodeGenerator(LayerConfig.type, LayerConfig.options, LayerConfig.id, "data");
			if( i == 0) {
				blockCodes.add(layerCode.getCode().importCode);
				blockCodes.add(netCode.getCode().importCode);
			}
			blockCodes.add(layerCode.getCode().workCode);
		}

		blockCodes.add(compileCode.getCode().workCode);
		blockCodes.add(fitCode.getCode().workCode);
		blockCodes.add(netCode.getCode().workCode);

		return blockCodes;
	}
}