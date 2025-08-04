package net.bit41.blockoptimizer;

import net.bit41.blockdata.CodeLang;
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

	private final ModelConfig modelConfig;
	private List<OptmCodeGenerator> optmCodeGeneratorList;

	public OptmManager(ModelConfig modelConfig , CodeLang codeLang){
		this.modelConfig = modelConfig;
	}
	public List<BlockCode> createCodes(BlockCode preprocessorCode){
		optmCodeGeneratorList = new ArrayList<>();
		optmCodeGeneratorList.add(new ModelBuildCodeGenerator(modelConfig , preprocessorCode));
		optmCodeGeneratorList.add(new ObjectiveOptmCodeGenerator(modelConfig));
		optmCodeGeneratorList.add(new StudyOptmCodeGenerator());
		optmCodeGeneratorList.add(new NetworkOptmCodeGenerator(modelConfig));
		List<BlockCode> blockCodes = new ArrayList<>();
		for(OptmCodeGenerator optmCodeGenerator : optmCodeGeneratorList){
			blockCodes.add(optmCodeGenerator.getCode());
		}
		return blockCodes;
	}
}
