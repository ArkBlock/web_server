package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerror.ParameterError;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParameterErrorChecker extends ModelErrorChecker {
    private final List<LayerConfig> layers;
    private final Map<Integer, LayerType> layerType;


    public ParameterErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.layers = modelConfig.layers;
        this.layerType = new HashMap<>();// id -> layerType
        super.Codelines = Codelines;
    }

    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();
        for(var layer : layers){
            if(layer.options.containsValue(0)){
                String msg = String.format("""
                                    ParameterError.
                                    Error : Probably The parameter of the layer%d is probably zero.
                                    ErrorLine: %d,
                                    """,
                        layer.id, getErrorLineIdx(layer.id));

                mes.add(new ParameterError(layer.id, getErrorLineIdx(layer.id), msg));
                return mes;
            }
        }
        return mes;
    }
}

