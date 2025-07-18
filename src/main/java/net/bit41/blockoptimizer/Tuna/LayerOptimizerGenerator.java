package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.*;
import net.bit41.codegenerator.codegenerator.CodeGenerator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LayerOptimizerGenerator extends CodeGenerator {
    private final LayerType type;
    private final Map<String, Object> options;
    private List<Integer> inputIds;
    private final int id;

    //----------------------------------------

    public LayerOptimizerGenerator(LayerConfig layerConfig, String layerName, List<Integer> inputIds){
        this.inputIds = inputIds;
        super.code = new BlockCode();

        this.type = layerConfig.type;
        this.options = layerConfig.options;
        this.id = layerConfig.id;
        createLayerCode(layerName);
    }
    public LayerOptimizerGenerator(LayerConfig layerConfig, String layerName){
        super.code = new BlockCode();

        this.type = layerConfig.type;
        this.options = layerConfig.options;
        this.id = layerConfig.id;
        createLayerCode(layerName);
    }
    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }
    //----------------------------------------

    private void createLayerCode(String layerName) {
        super.code.importCode = """
				from keras import layers
				""";
        String optCode = createOptionCode();
        if(inputIds == null) {
            super.code.workCode = String.format(
                    "    %s = layers.%s(%s)(input_layer)\n", layerName , type, optCode);
        }
        else if(inputIds.size() <= 1) {
            super.code.workCode = String.format(
                    "    %s = layers.%s(%s)(layer%d)\n", layerName , type, optCode , inputIds.getFirst());
        }
        else {
            String layeradd = " layer_add = layers.add([";
            for(int inputId : inputIds){
                layeradd += "layer" + String.format("%d", inputId) + ",";
            }
            layeradd = layeradd.substring(0, layeradd.length() - 1);
            layeradd+= "])\n";
            super.code.workCode = layeradd +
                    String.format(" %s = layers.%s(%s)(layer_add)\n", layerName , type , optCode);
        }
    }

    private String createOptionCode() {
        StringBuilder optionCode = new StringBuilder();
        for(var opt : options.entrySet()){
            switch (opt.getValue()) {
                case Integer i -> optionCode.append(
                        String.format("%s=trial.suggest_int(name=%s, ),", opt.getKey(), (int) opt.getValue()));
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
