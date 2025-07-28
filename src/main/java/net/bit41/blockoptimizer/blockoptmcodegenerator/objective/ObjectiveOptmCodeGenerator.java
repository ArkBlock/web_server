package net.bit41.blockoptimizer.blockoptmcodegenerator.objective;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

public class ObjectiveOptmCodeGenerator extends OptmCodeGenerator {

	public ObjectiveOptmCodeGenerator(){
		super.code = new BlockCode();
		createCode();
	}

	@Override
	protected void createCode() {
		super.code.workCode = """
				def objective(trial):
					try:
						model = model_build(trial)
						model.fit(train_data , train_label, epochs=10 , batch_size=32 , validation_split=0.2)
						loss , acc = model.evaluate(test_data , test_label)
						return acc
					except:
						return 0.0
				""";
	}
}
