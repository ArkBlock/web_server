package net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;
import net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders.layeroptiondto.LayerOptionConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders.layeroptiondto.ParamConfig;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LayerOptmCodeGenerator extends OptmCodeGenerator {

	private final LayerConfig layerConfig;
	private final String layerName;
	private final List<Integer> inputIds;
	private Map<String,ParamConfig> paramConfigs;

	private void initLayerTunningOptionConfig(){
		try {
			InputStream is = LayerOptmCodeGenerator
					.class
					.getClassLoader()
					.getResourceAsStream("layer_tuning_options.json");
			ObjectMapper objectMapper = new ObjectMapper();
			LayerOptionConfig layerOptionConfig = objectMapper.readValue(is , LayerOptionConfig.class);
			paramConfigs = layerOptionConfig.layers.get(layerConfig.type);
		} catch (Exception e){
			System.out.println(e.getMessage());
		}
	}
	public LayerOptmCodeGenerator(LayerConfig layerConfig , String layerName , List<Integer> inputIds){
		super.code       = new BlockCode();
		this.layerConfig = layerConfig;
		this.layerName   = layerName;
		this.inputIds    = inputIds;
		initLayerTunningOptionConfig();

		createCode();
	}
	@Override
	protected void createCode() {
		String option = createOptionCode();
		String layerAdd = createAddLayerCode();

		super.code.workCode = switch (inputIds.size()){
			case 0 -> createLayerWorkCode(option , "input_layer");
			case 1 -> createLayerWorkCode(option , String.format("layer%d" , inputIds.getFirst()));
			default -> layerAdd + createLayerWorkCode(option , "layer_add");
		};
	}

	private String createLayerWorkCode(String option , String prevLayerName){
		 return String.format("""
					\t%s = layers.%s(%s)(%s)
					""", layerName , layerConfig.type , option , prevLayerName);
	}

	private String createOptionCode() {
		StringBuilder optionCode = new StringBuilder();
		for(var option : layerConfig.options.entrySet()) {
			if(Objects.equals(layerName, "output_layer")){
				optionCode.append(createOptionCode(option));
			}
			else if(paramConfigs != null && isIncludeOption(option)) {
				optionCode.append(createOptionCode(paramConfigs.get(option.getKey()), option.getKey()));
			} else {
				optionCode.append(createOptionCode(option));
			}
		}
		if(!optionCode.isEmpty())
			optionCode = new StringBuilder(optionCode.substring(0, optionCode.length() - 3));
		return optionCode.toString();
	}
	private String createOptionCode(ParamConfig paramConfig, String paramName) {
		if (paramConfig == null) return "";
		String key = String.format("%d_%s", layerConfig.id, paramName);
		if (paramConfig.isCategorical() && paramConfig.choices != null) {
			StringBuilder choicesStr = new StringBuilder("[");

			if (paramConfig.choices instanceof List<?>) {
				List<?> outerList = (List<?>) paramConfig.choices;

				boolean isNested = !outerList.isEmpty() && outerList.get(0) instanceof List;

				for (int i = 0; i < outerList.size(); i++) {
					Object elem = outerList.get(i);

					if (isNested) {
						List<?> innerList = (List<?>) elem;
						choicesStr.append("(");
						for (int j = 0; j < innerList.size(); j++) {
							choicesStr.append(innerList.get(j).toString());
							if (j < innerList.size() - 1) choicesStr.append(",");
						}
						choicesStr.append(")");
					} else {
						choicesStr.append("\""+elem.toString()+"\"");
					}

					if (i < outerList.size() - 1) choicesStr.append(",");
				}
			}

			choicesStr.append("]");
			return String.format("%s=trial.suggest_categorical(\"%s\", %s), ", paramName, key, choicesStr);
		}
		if (paramConfig.min != null && paramConfig.max != null) {
			return String.format("%s=trial.suggest_int(\"%s\", %d, %d , step=%d) , ",paramName, key, paramConfig.min, paramConfig.max , paramConfig.min);
		}
		if (paramConfig.minFloat != null && paramConfig.maxFloat != null) {
			return String.format("%s=trial.suggest_float(\"%s\", %f, %f , log=True) , ",paramName, key, paramConfig.minFloat, paramConfig.maxFloat);
		}
		return "";
	}
	private String createOptionCode(Map.Entry<String , Object> option){
		StringBuilder optionCode = new StringBuilder();
		switch (option.getValue()) {
			case String s -> optionCode.append(String.format("%s=\"%s\" , ", option.getKey(), s));
			case Double d -> optionCode.append(String.format("%s=%f , ", option.getKey(), d));
			case Integer i -> optionCode.append(String.format("%s=%d , ", option.getKey(), i));
			case Boolean b ->optionCode.append(String.format("%s=%s , ",option.getKey(),
					(b.toString().substring(0,1).toUpperCase()
							+ b.toString().substring(1).toLowerCase())));
			case List<?> objects ->
					optionCode.append(String.format("%s=%s , ", option.getKey(), createOptionCode(objects)));
			case null, default -> optionCode.append(" , ");
		}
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

	private String createAddLayerCode(){
		StringBuilder layerAdd = new StringBuilder("\tlayer_add = layers.add([");
		for(int inputId : inputIds){
			layerAdd.append("layer").append(String.format("%d", inputId)).append(",");
		}
		layerAdd = new StringBuilder(layerAdd.substring(0, layerAdd.length() - 1));
		layerAdd.append("])\n");
		return layerAdd.toString();
	}

	private boolean isIncludeOption(Map.Entry<String , Object> option){
		for(var paramconfig : paramConfigs.entrySet()){
			if(Objects.equals(option.getKey(), paramconfig.getKey())) return true;
		}
		return false;
	}
}
