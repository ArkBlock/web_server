package net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders.CompileOptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders.LayersOptmCodeGenerator;

public class ModelBuildCodeGenerator extends OptmCodeGenerator {

	private final ModelConfig modelConfig;
	private final String[] preprocessingCodes;
	private String importCode;

	public ModelBuildCodeGenerator(ModelConfig modelConfig , BlockCode blockPreprocessorCode){
		super.code = new BlockCode();
		this.modelConfig = modelConfig;
		preprocessingCodes = new String[]{"", ""};
		PreprocessoerCodeSplit(blockPreprocessorCode);

		createCode();
	}
	@Override
	protected void createCode() {
		super.code.importCode ="""
				from keras.models import Model
				from keras import layers
				""";
		var layersOptmCodeGenerator = new LayersOptmCodeGenerator(modelConfig);
		var compileOptimizerGenerator = new CompileOptmCodeGenerator();
		super.code.workCode = String.format("""
				%s
				def model_build(trial):
				\t%s
				%s
					model = Model(inputs=input_layer , outputs=output_layer)
				%s
					return model
				""",
				preprocessingCodes[0],
				preprocessingCodes[1],
				layersOptmCodeGenerator.getCode().workCode,
				compileOptimizerGenerator.getCode().workCode);
	}
	private void PreprocessoerCodeSplit(BlockCode blockPreprocessorCode){
		importCode += blockPreprocessorCode.importCode;
		String[] codes = blockPreprocessorCode.workCode.split("\n");
		for(String code : codes){
			if(code.contains("input_layer")){ preprocessingCodes[1] = code; }
			else { preprocessingCodes[0] += code+"\n"; }
		}
	}
}
