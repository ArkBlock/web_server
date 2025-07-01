package net.bit41.blockintellisense.modelerrorv2.modelerrorchecker;

import net.bit41.blockintellisense.modelerrorv2.modelerror.ModelError;
import java.util.List;

public abstract class ModelErrorChecker {

	protected String message;
	public abstract List<ModelError> check();
}
