package net.bit41.blockintellisense;

import net.bit41.blockintellisense.modelerror.ModelError;
import java.util.List;

public class ModelErrors {

	public List<ModelError> modelErrorList;
	public ModelErrors(List<ModelError> modelErrorList){
		this.modelErrorList = modelErrorList;
	}

	@Override
	public String toString(){
		StringBuilder errors = new StringBuilder();
		for(var error : modelErrorList){
			errors.append(error.line).append("\n");
			errors.append(error.message).append("\n");
		}
		return errors.toString();
	}
}
