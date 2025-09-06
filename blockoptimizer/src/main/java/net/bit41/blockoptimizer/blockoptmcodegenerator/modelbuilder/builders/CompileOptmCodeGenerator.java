package net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

public class CompileOptmCodeGenerator extends OptmCodeGenerator {

	public CompileOptmCodeGenerator(){
		super.code = new BlockCode();
		createCode();
	}

	@Override
	protected void createCode() {
		super.code.workCode = """
				\toptimizer = trial.suggest_categorical(name="model_optimizer" , choices=["rmsprop" , "adam" , "sgd"])
				\tloss = trial.suggest_categorical(name="model_loss" , choices=["sparse_categorical_crossentropy" , "categorical_crossentropy"])
				\tmodel.compile(optimizer=optimizer,loss=loss,metrics=["accuracy"])
				""";
	}
}
