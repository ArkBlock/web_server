package net.bit41.blockintellisense.errorchecker;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockintellisense.errorchecker.dimensionerrorcheck.DimensionErrorCheck;
import net.bit41.blockintellisense.errorchecker.modeldto.ModelConfig;
import net.bit41.blockintellisense.errorchecker.valueerror.ValueErrorCheck;

public class ErrorChecker {
	ModelConfig modelConfig;

	DimensionErrorCheck dimensionEC;
	ValueErrorCheck valueEC;

	public String Check(String jsonData) throws JsonProcessingException {
		ObjectMapper om = new ObjectMapper();
		this.modelConfig = om.readValue(jsonData, ModelConfig.class);
		dimensionEC = new DimensionErrorCheck(modelConfig.layers);
		String massage = dimensionEC.check();
		if(null != massage){
			massage = ErrorType.DimensionError +": "+massage+"\n";
		}
		return massage;
	}
}
