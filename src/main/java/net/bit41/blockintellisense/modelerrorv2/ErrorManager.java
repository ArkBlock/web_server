package net.bit41.blockintellisense.modelerrorv2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockintellisense.modelerrorv2.modeldto.ModelConfig;
import net.bit41.blockintellisense.modelerrorv2.modelerror.ModelError;
import net.bit41.blockintellisense.modelerrorv2.modelerrorchecker.DimensionErrorChecker;
import net.bit41.blockintellisense.modelerrorv2.modelerrorchecker.ValueErrorChecker;

import java.util.ArrayList;
import java.util.List;

public class ErrorManager {

	private final List<ModelError> errors;
	public ModelConfig modelConfig;
	public ErrorManager(){
		errors = new ArrayList<>();
	}

	public ModelErrors errorCheck(String jsonData) throws JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		modelConfig = mapper.readValue(jsonData, ModelConfig.class);
		DimensionErrorChecker dimensionEC = new DimensionErrorChecker(modelConfig.layers);
		ValueErrorChecker valueEC = new ValueErrorChecker(modelConfig.layers);

		errors.addAll(dimensionEC.check());
		errors.addAll(valueEC.check());
		return new ModelErrors(errors);
	}
}