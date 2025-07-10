package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockintellisense.modelerror.ModelError;
import java.util.List;

public abstract class ModelErrorChecker {

	protected String message;
	public abstract List<ModelError> check();
}
