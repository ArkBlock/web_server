package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockintellisense.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerror.OutputDimensionError;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OutputDimensionErrorChecker extends ModelErrorChecker {
    private final List<LayerConfig> layers;
    private final Map<Integer, LayerType> layerType;
    private OutputDimensionErrorChecker self;


    public OutputDimensionErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.layers = modelConfig.layers;
        this.layerType = new HashMap<>();// id -> layerType
        super.Codelines = Codelines;
        self = this;
    }

    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();
        ErrorMessageManager message = new ErrorMessageManager((ModelErrorChecker) self);

        LayerConfig lastLayer= layers.getLast();
        if(!(lastLayer.type == LayerType.Dense || lastLayer.type == LayerType.Flatten)){
            /*mes.add(new OutputDimensionError(
                    lastLayer.id, getErrorLineIdx(lastLayer.id),
                    String.format(
                            """
                            Value Error.
                            Error : The last layer must have a one-dimensional end dimension.
                            ErrorLine: %d,
                            """,
                            lastLayer.id, getErrorLineIdx(lastLayer.id))
            ));*/
            mes.addAll(message.OutputDimensionError(lastLayer));
            return mes;
        }
        return mes;
    }
}
