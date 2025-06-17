package net.bit41.codemaker;

import javax.lang.model.type.NullType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

class LayersCode{
	private LayersCode(){}
	private List<Layer> layers;

	public static LayersCode createLayersCode(CodeData codeData){
		LayersCode layersCode = new LayersCode();
		layersCode.layers = codeData.layers;
		return layersCode;
	}
	public String getCode(){
		String layerscode = "";
		for(var layer : this.layers) {
			layerscode += createCodeLayer(layer);
		}
		return layerscode.substring(0,layerscode.length()-1);
	}

	private static String createCodeLayer(Layer layer){
		String optCode = getOptionCode(layer);
		String type =  layer.type.substring(0,1).toUpperCase() + layer.type.substring(1);
		return String.format("model.add(layers.%s(%s))\n", type, optCode);
	}

	private static String getOptionCode(Layer layer) {
		StringBuilder optionCode = new StringBuilder();
		for(var opt : layer.options.entrySet()){
			if(opt.getValue() instanceof Integer)      { optionCode.append(String.format("%s=%d,", opt.getKey(), (int) opt.getValue())); }
			else if(opt.getValue() instanceof String)  { optionCode.append(String.format("%s=\"%s\",", opt.getKey(), (String) opt.getValue())); }
			else if(opt.getValue() instanceof Float)   { optionCode.append(String.format("%s=%f,", opt.getKey(), (Float) opt.getValue())); }
			else if(opt.getValue() instanceof List<?>) {
				optionCode.append(String.format("%s=%s,", opt.getKey(), getOptionCode((List<?>) opt.getValue())));
			}
			else { optionCode.append(","); }
		}
		if(!optionCode.isEmpty())
			optionCode = new StringBuilder(optionCode.substring(0, optionCode.length() - 1));
		return optionCode.toString();
	}
	private static String getOptionCode(List<?> list) {
		String optionCode = "(";
		for(var obj : list){
			if(obj instanceof Integer)      { optionCode += String.format("%d,",(int)obj); }
			else if(obj instanceof List<?>) { optionCode += String.format("%s,", getOptionCode((List<?>)obj));	}
		}
		optionCode = optionCode.substring(0,optionCode.length()-1);
		return optionCode + ")";
	}
}


