package BACKUP;

import net.bit41.blockdata.InputType;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockintellisense.LayerDimensionType;
import net.bit41.blockintellisense.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerrorchecker.ModelErrorChecker;

import java.util.ArrayList;
import java.util.List;

public class DimensionErrorChecker extends ModelErrorChecker {
    private final List<LayerConfig> layers;
    private final List<InputConfig> inputs;

    public DimensionErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.layers = modelConfig.layers;
        this.inputs = modelConfig.inputs;
        super.Codelines = Codelines;
    }

    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();

        int[] value = new int[0];
        int dimension = 0;
        InputType Data = inputs.getFirst().type;
        switch (Data) {
            case Cifar10:
                value = new int[]{32, 32, 3};
                dimension = 4;
                break;
            case Mnist:
            case FashionMnist:
                value = new int[]{28 * 28, 1};
                dimension = 2;
                break;
        }
        int firstLayerInputDim = LayerDimensionType.typeToDimensionType(layers.getFirst().type).input_Dim();
        if (firstLayerInputDim != dimension) {
            mes.add(new DimensionError(
                    layers.getFirst().id,
                    firstLayerInputDim,
                    dimension,
                    getErrorLineIdx(layers.getFirst().id),
                    String.format(
                            """
                            Dimension Error: Input data dim [%d] != first layer [%d] input dim
                            Line %d: Input mismatch with first layer
                            """,
                            dimension, firstLayerInputDim,
                            layers.getFirst().id)
            ));
        }

        for (int i = 0; i < layers.size() - 1; i++) {
            int next_inputdim = LayerDimensionType.typeToDimensionType(layers.get(i + 1).type).input_Dim();
            int cur_outputdim = LayerDimensionType.typeToDimensionType(layers.get(i).type).output_Dim();

            if ((cur_outputdim == 0 && next_inputdim == 0)) {
                mes.add(new DimensionError(
                        layers.get(i).id,
                        cur_outputdim,
                        dimension,
                        getErrorLineIdx(layers.get(i).id),
                        String.format(
                                """
                                 Dimension Error: %d layer has 0 dimension output or input.
                                 %d layer, Error
                                 """,
                                layers.get(i).id,
                                getErrorLineIdx(layers.get(i).id))
                ));
            }
            if ((next_inputdim != cur_outputdim) && next_inputdim != 0 && cur_outputdim !=0) {
                mes.add(new DimensionError(
                        layers.get(i).id,
                        next_inputdim,
                        dimension,
                        getErrorLineIdx(layers.get(i).id),
                        String.format(
                                """
                                Dimension Error: layer%d output [%d]dim => next layer%d input[%d]dim
                                layer%d, %dLine Error
                                """,
                                layers.get(i).id, cur_outputdim,
                                layers.get(i + 1).id, next_inputdim,
                                layers.get(i).id, getErrorLineIdx(layers.get(i).id))
                ));
            }
        }
        int LastLayerOutputDim = LayerDimensionType.typeToDimensionType(layers.getLast().type).output_Dim();
        int cur_outputdim = LayerDimensionType.typeToDimensionType(layers.getLast().type).output_Dim();
        if (cur_outputdim != LastLayerOutputDim) {
            mes.add(new DimensionError(
                    layers.getFirst().id,
                    firstLayerInputDim,
                    dimension,
                    getErrorLineIdx(layers.getLast().id),
                    String.format(
                            """
                                    Dimension Error: Output data dim [%d] != Last layer [%d] Output dim
                                    Line %d: Output mismatch with Last layer
                                    """,
                            dimension, LastLayerOutputDim,
                            getErrorLineIdx(layers.getLast().id))
            ));
        }
        return mes;
    }
}