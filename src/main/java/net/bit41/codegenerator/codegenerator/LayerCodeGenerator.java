package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.blockdata.BlockCode;

import java.util.List;
import java.util.Map;

public class LayerCodeGenerator extends CodeGenerator {

	private final LayerType type;
	private final Map<String, Object> options;
	private final int idx;

	//----------------------------------------

	public LayerCodeGenerator(LayerType type, Map<String, Object> options, Integer idx, String dataname){
		super.code = new BlockCode();

		this.type = type;
		this.options = options;
		this.idx = idx;
		createLayerCode(dataname);
	}
	//----------------------------------------
	@Override
	public BlockCode getCode() {
		return super.code;
	}
	//----------------------------------------

	private void createLayerCode(String dataname) {
		super.code.importCode = """
				from keras import layers
				
				""";
		String optCode = createOptionCode();
		switch (dataname){
			//case "input_layer" : super.code = "input_layer = layers.Input(shape=(28*28,))\n"; break;
			case "output_layer" : super.code.workCode = String.format("output_layer = layers.%s(%s)(data)\n",
					type.toString(), optCode); break;
			case "data" : super.code.workCode = String.format("data = layers.%s(%s)(data)\n",
					type.toString(), optCode); break;
			default:
				super.code.workCode = String.format("data = layers.%s(%s)(input_layer)\n", type.toString(), optCode);
				//"data = layers.%s(%s)(input_layer)\n"
		}
	}

	private String createOptionCode() {
		StringBuilder optionCode = new StringBuilder();
		for(var opt : options.entrySet()){
			switch (opt.getValue()) {
				case Integer i -> optionCode.append(String.format("%s=%d,", opt.getKey(), (int) opt.getValue()));
				case String s -> optionCode.append(String.format("%s=\"%s\",", opt.getKey(), s));
				case Float v -> optionCode.append(String.format("%s=%f,", opt.getKey(), v));
				case Boolean b ->optionCode.append(String.format("%s=%s,",opt.getKey(),
						(b.toString().substring(0,1).toUpperCase()
								+ b.toString().substring(1).toLowerCase())));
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
		for(var obj : list) {
			if (obj instanceof Integer) {
				optionCode.append(String.format("%d,", (int) obj));
			} else if (obj instanceof List<?>) {
				optionCode.append(String.format("%s,", createOptionCode((List<?>) obj)));
			}
		}
		optionCode = new StringBuilder(optionCode.substring(0, optionCode.length() - 1));
		return optionCode + ")";
	}
}
