package net.bit41.codemaker;

import java.util.List;

class ComplieCode {
	private ComplieCode(){}
	private String optimizer;
	private String loss;
	private List<String> metrics;

	public static ComplieCode createCompileCode(CodeData codeData){
		ComplieCode complieCode = new ComplieCode();
		complieCode.optimizer = codeData.compile.optimizer;
		complieCode.loss = codeData.compile.loss;
		complieCode.metrics = codeData.compile.metrics;
		return complieCode;
	}
	public String getCode(){
		StringBuilder metrics = new StringBuilder();
		for(var met : this.metrics){
			metrics.append(met);
		}
		return String.format("model.compile(\n" +
				"    optimizer=\"%s\",\n" +
				"    loss=\"%s\",\n" +
				"    metrics=[\"%s\"]\n" +
				")" ,optimizer, loss, metrics.toString());
	}
}
