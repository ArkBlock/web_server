package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockintellisense.LayerDimensionType;
import net.bit41.blockintellisense.modelerror.*;

import java.util.ArrayList;
import java.util.List;

public class ErrorMessageManager {
    List<ModelError> mes = new ArrayList<>();
    ModelErrorChecker ErrorChecker;

    public ErrorMessageManager(ModelErrorChecker ErrorChecker){
        this.ErrorChecker = ErrorChecker;
    }

    public List<ModelError> valueEqualError(LayerConfig layer){
        String msg = String.format("""
                                    Value Error.
                                    Error : layer%d | %s Layer value is different from the next layer's value.
                                                      Recommendation to check the %s Layer.
                                    ErrorLine: %d,
                                    """,
                layer.id, layer.type, layer.type, ErrorChecker.getErrorLineIdx(layer.id));
        mes.add(new ValueError(layer.id, ErrorChecker.getErrorLineIdx(layer.id), msg));
        return mes;
    }

    public List<ModelError> valueReshapeError(LayerConfig layer){
        String msg = String.format("""
                                    Value Error.
                                    Error : layer%d | Reshape's value is different from the next layer's value.
                                                      Recommendation to check the reshape parameter.
                                    ErrorLine: %d,
                                    """,
                layer.id, ErrorChecker.getErrorLineIdx(layer.id));
        mes.add(new ValueError(layer.id, ErrorChecker.getErrorLineIdx(layer.id), msg));
        return mes;
    }

    public List<ModelError> valueZeroError(LayerConfig layer){
        String msg = String.format("""
                                    Value Error.
                                    Error : Probably the value of the layer%d is zero.
                                    ErrorLine: %d,
                                    """,
                layer.id, ErrorChecker.getErrorLineIdx(layer.id));
        mes.add(new ValueError(layer.id, ErrorChecker.getErrorLineIdx(layer.id), msg));
        return mes;
    }

    public List<ModelError> valueLastLayerError(List<LayerConfig> layers){
        String msg = String.format(
                """
                        Value Error.
                        Error : Probably the value of the output_layer is zero.
                        ErrorLine: %d,
                        """,
                ErrorChecker.getErrorLineIdx(layers.getLast().id));
        mes.add(new ValueError(layers.getLast().id, ErrorChecker.getErrorLineIdx(layers.getLast().id), msg));
        return mes;
    }

    /*public List<ModelError> dimensionReshapeError(int recvLayer_id, LayerDimensionType recvLayerType, LayerConfig layer, int sendDim, int recvDim){
                mes.add(new DimensionError(
                        recvLayer_id, sendDim, recvDim, ErrorChecker.getErrorLineIdx(recvLayer_id),
                        String.format("""
                                    Error : Block %d | %s
                                    layer%d : dimension of %s, SendDim = [%d] | RecvDim = [%d]
                                    line %d
                                    """,
                                recvLayer_id, recvLayerType, layer.id, recvLayerType, sendDim, recvDim, ErrorChecker.getErrorLineIdx(recvLayer_id))
                ));
        return mes;
    }*/

    public List<ModelError> dimensionDifferentError(int recvLayer_id, LayerDimensionType recvLayerType, LayerConfig layer, int sendDim, int recvDim){
        mes.add(new DimensionError(
                recvLayer_id, sendDim, recvDim, ErrorChecker.getErrorLineIdx(recvLayer_id),
                String.format("""
                                    Error : Block %d | %s
                                    layer%d SendDim[%d], layer%d receiveDim[%d] is Different.
                                    line %d
                                    """,
                        recvLayer_id,recvLayerType,layer.id, sendDim, recvLayer_id, recvDim, ErrorChecker.getErrorLineIdx(recvLayer_id))
        ));
        return mes;
    }

    public List<ModelError> dimensionInputError(int inputDim, int recvDim, int recvId){
        mes.add(new DimensionError(
                recvId, inputDim, recvDim, ErrorChecker.getErrorLineIdx(recvId),
                String.format("""
                                Layer%d
                                input_layer outputDim[%d] : layer%d inputDim[%d] is Different.
                                ErrorLine %d
                                """,
                        recvId, inputDim, recvId, recvDim, ErrorChecker.getErrorLineIdx(recvId))
        ));
        return mes;
    }

    public List<ModelError> TensorMergeLayerError(LayerConfig layer, List<Integer> prevIds, int errorLine){
        mes.add(new TensorMergeError(layer.id, prevIds, errorLine,
                String.format(
                        """
                        TensorMerge Error.
                        Error layer%d : The tensor Merge of the incoming layers are different.
                        PrevLayer : %s
                        CodeLine %d
                        """
                        , layer.id, prevIds, errorLine-1)
        ));
        return mes;
    }

    public List<ModelError> OutputDimensionError(LayerConfig lastLayer){
        mes.add(new OutputDimensionError(
                lastLayer.id, ErrorChecker.getErrorLineIdx(lastLayer.id),
                String.format(
                        """
                        Value Error.
                        Error : The last layer must have a one-dimensional end dimension.
                        ErrorLine: %d,
                        """,
                        lastLayer.id, ErrorChecker.getErrorLineIdx(lastLayer.id))
        ));
        return mes;
    }
}
