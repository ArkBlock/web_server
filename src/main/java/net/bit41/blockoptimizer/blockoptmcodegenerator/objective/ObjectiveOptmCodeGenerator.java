package net.bit41.blockoptimizer.blockoptmcodegenerator.objective;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

public class ObjectiveOptmCodeGenerator extends OptmCodeGenerator {

	ModelConfig modelConfig;
	public ObjectiveOptmCodeGenerator(ModelConfig modelConfig){
		super.code = new BlockCode();
		this.modelConfig = modelConfig;
		createCode();
	}

	@Override
	protected void createCode() {
		super.code.workCode = String.format("""
				def objective(trial):
					try:
						model = model_build(trial)
						model.fit(train_data , train_label, epochs=%d , batch_size=%d , validation_split=0.2)
						loss , acc = model.evaluate(test_data , test_label)
						return acc
					except:
						return 0.0
				""",
				modelConfig.fit.epochs,
				modelConfig.fit.batch_size);
	}
}
