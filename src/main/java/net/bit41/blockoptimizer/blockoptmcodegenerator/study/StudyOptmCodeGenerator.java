package net.bit41.blockoptimizer.blockoptmcodegenerator.study;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

public class StudyOptmCodeGenerator extends OptmCodeGenerator {

	public StudyOptmCodeGenerator() {
		super.code = new BlockCode();
		createCode();
	}

	@Override
	protected void createCode() {
		super.code.importCode = """
				from optuna import create_study
				""";
		super.code.workCode = """
				study = create_study(direction="maximize")
				study.optimize(objective , n_trials=10)
				""";
	}
}
