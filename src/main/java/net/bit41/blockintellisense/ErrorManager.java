package net.bit41.blockintellisense;

import com.fasterxml.jackson.core.JsonProcessingException;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerrorchecker.*;
import net.bit41.blockdata.modeldto.*;

import java.util.ArrayList;
import java.util.List;

public class ErrorManager {

	private final List<ModelError> errors;
	public ModelConfig modelConfig;
	public ErrorManager(ModelConfig modelConfig){
		this.modelConfig = modelConfig;
		errors = new ArrayList<>();
	}

	public ModelErrors errorCheck() throws JsonProcessingException {
		DimensionErrorChecker dimensionEC = new DimensionErrorChecker(modelConfig.layers);
		ValueErrorChecker valueEC = new ValueErrorChecker(modelConfig.layers);

		errors.addAll(dimensionEC.check());
		errors.addAll(valueEC.check());
		return new ModelErrors(errors);
	}
}