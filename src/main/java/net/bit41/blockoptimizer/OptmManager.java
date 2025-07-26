package net.bit41.blockoptimizer;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.ModelBuildCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.network.NetworkOptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.objective.ObjectiveOptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.study.StudyOptmCodeGenerator;

import java.util.ArrayList;
import java.util.List;

public class OptmManager {

	private final BlockCode code;
	private final List<OptmCodeGenerator> optmCodeGeneratorList;

	public OptmManager(ModelConfig modelConfig , BlockCode blockPreprocessorCode){
		code = new BlockCode();
		optmCodeGeneratorList = new ArrayList<>();
		optmCodeGeneratorList.add(new ModelBuildCodeGenerator(modelConfig , blockPreprocessorCode));
		optmCodeGeneratorList.add(new ObjectiveOptmCodeGenerator());
		optmCodeGeneratorList.add(new StudyOptmCodeGenerator());
		optmCodeGeneratorList.add(new NetworkOptmCodeGenerator(modelConfig));

		createCode();
	}

	public BlockCode getCode(){
		return code;
	}

	private void createCode(){
		for(OptmCodeGenerator optmCodeGenerator : optmCodeGeneratorList){
			this.code.importCode += optmCodeGenerator.getCode().importCode;
			this.code.workCode += optmCodeGenerator.getCode().workCode;
		}
	}
}
