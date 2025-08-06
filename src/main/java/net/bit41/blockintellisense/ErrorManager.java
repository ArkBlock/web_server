package net.bit41.blockintellisense;

import com.fasterxml.jackson.core.JsonProcessingException;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerrorchecker.*;
import net.bit41.blockdata.modeldto.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ErrorManager {
	private final List<ModelError> errors;
	public ModelConfig modelConfig;
	private List<String> codelines;

	public ErrorManager(ModelConfig modelConfig, String pythonCode){
		this.modelConfig = modelConfig;
		this.codelines = new ArrayList<>();
		codelines = Arrays.stream(pythonCode.split("\n")).toList();
		errors = new ArrayList<>();
	}

	public ModelErrors errorCheck() throws JsonProcessingException {
		//ParameterErrorChecker ParameterEC			= null;
		DimensionErrorChecker dimensionEC 			= null;
		ValueErrorChecker valueEC 		  			= null;
		TensorMergeErrorChecker TensorMergerEC 		= null;
		OutputDimensionErrorChecker OutputDimensionEC = null;

		dimensionEC = new DimensionErrorChecker(modelConfig, codelines);
		errors.addAll(dimensionEC.check());

		if(errors.isEmpty()) {
			valueEC = new ValueErrorChecker(modelConfig, codelines);
			List<ModelError>modelErrors = valueEC.check();
			errors.addAll(modelErrors);
		}

		if(errors.isEmpty()) {
			TensorMergerEC = new TensorMergeErrorChecker(modelConfig, codelines , valueEC.getValueMap());
			errors.addAll(TensorMergerEC.check());
		}

		if(errors.isEmpty()) {
			OutputDimensionEC = new OutputDimensionErrorChecker(modelConfig, codelines);
			errors.addAll(OutputDimensionEC.check());
		}

		return new ModelErrors(errors);
	}
}