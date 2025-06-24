package net.bit41.modelcodegenerator.codegenerator;

import java.util.List;
import java.util.Map;

public class LayerCodeGenerator extends CodeGenerator {

	private final LayerType type;
	private final Map<String, Object> options;
	private final int idx;
	//----------------------------------------
	public LayerCodeGenerator(LayerType type,Map<String, Object> options, int idx){
		this.type = type;
		this.options = options;
		this.idx = idx;
		createLayerCode();
	}
	//----------------------------------------
	@Override
	public String getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createLayerCode(){
		String optCode = createOptionCode();
		super.code = String.format("model.add(layers.%s(%s))\n", type.toString(), optCode);
	}
	private String createOptionCode() {
		StringBuilder optionCode = new StringBuilder();
		for(var opt : options.entrySet()){
			switch (opt.getValue()) {
				case Integer i -> optionCode.append(String.format("%s=%d,", opt.getKey(), (int) opt.getValue()));
				case String s -> optionCode.append(String.format("%s=\"%s\",", opt.getKey(), s));
				case Float v -> optionCode.append(String.format("%s=%f,", opt.getKey(), v));
				case List<?> objects ->
						optionCode.append(String.format("%s=%s,", opt.getKey(), createOptionCode(objects)));
				case null, default -> optionCode.append(",");
			}
		}
		if(!optionCode.isEmpty())
			optionCode = new StringBuilder(optionCode.substring(0, optionCode.length() - 1));
		return optionCode.toString();
	}
	private String createOptionCode(List<?> list) {
		StringBuilder optionCode = new StringBuilder("(");
		for(var obj : list){
			if(obj instanceof Integer)      { optionCode.append(String.format("%d,", (int) obj)); }
			else if(obj instanceof List<?>) { optionCode.append(String.format("%s,", createOptionCode((List<?>) obj)));	}
		}
		optionCode = new StringBuilder(optionCode.substring(0, optionCode.length() - 1));
		return optionCode + ")";
	}
}
