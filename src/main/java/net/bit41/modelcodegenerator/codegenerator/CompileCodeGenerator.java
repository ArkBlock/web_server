package net.bit41.modelcodegenerator.codegenerator;

//import net.bit41.modelcodegenerator.modeldto.ModelConfig;

import java.util.List;

public class CompileCodeGenerator extends CodeGenerator {

	private final String optimizer;
	private final String loss;
	private final List<String> metrics;
	//----------------------------------------
	public CompileCodeGenerator(String optimizer, String loss , List<String> metrics){
		this.optimizer = optimizer;
		this.loss = loss;
		this.metrics = metrics;
		createCompileCode();
	}
	//----------------------------------------
	@Override
	public String getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createCompileCode(){
		StringBuilder metrics = new StringBuilder();
		for(var met : this.metrics){
			metrics.append(met);
		}
		super.code =  String.format("""
				
				
				model = Model(inputs = input_layer, outputs = output_layer)
				
				model.compile(
				    optimizer="%s",
				    loss="%s",
				    metrics=["%s"]
				)
				
				
				""",optimizer, loss, metrics);
	}
}
