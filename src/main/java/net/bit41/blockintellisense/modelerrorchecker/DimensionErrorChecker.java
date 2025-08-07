package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.InputType;
import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockintellisense.LayerDimensionType;
import net.bit41.blockintellisense.modelerror.ModelError;

import net.bit41.blockdata.modeldto.LayerConfig;

import java.util.*;
import java.util.List;

public class DimensionErrorChecker extends ModelErrorChecker {
    private final List<LayerConfig> layers;
    private final List<InputConfig> inputs;
    private final Map<Integer, LayerType> layerType;
    private final Map<Integer, Integer> layerDim; // id -> Dimension
    private final ModelGraph graph;


    public DimensionErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.layers = modelConfig.layers;
        this.inputs = modelConfig.inputs;
        this.layerType = new HashMap<>();// id -> layerType
        this.layerDim = new HashMap<>();// id -> Dimension
        this.graph = new ModelGraph(layers); // 연결된 레이어 id
        super.Codelines = Codelines;
        initLayerDimension();
        initLayerType();
    }

    private void initLayerType(){
        for(var layer : layers){
            layerType.put(layer.id , layer.type);
        }
    }

    private void initLayerDimension(){
        for(var layer : layers){
            int sendDim = LayerDimensionType.typeToDimensionType(layer.type).output_Dim();
            layerDim.put(layer.id, sendDim);
        }
    }

    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();
        ErrorMessageManager message = new ErrorMessageManager(this);

        //------------------------ 시작레이어
        InputType inputType = inputs.getFirst().type; // 데이터 불러오기 ex) cifar10 or mnist

        // 내장되어 있는 데이터의 차원을 명시해서 가지고 있음
        int inputDim = 0;
        switch (inputType) {
            case InputType.Mnist,
                 InputType.FashionMnist,
                 InputType.Cifar10,
                 InputType.Cifar100 -> inputDim = 4;
            case InputType.Custom -> {
                if(inputs.getFirst().image_size != null) {
                    inputDim = inputs.getFirst().image_size.size() + 1;
                }
            }
            default -> inputDim = 0;
        }
        /* cur 레이어의 차원이, 이전 레이어에서 내려오는 차원과 같은 지 비교.
        *   같지 않다면, 오류 메시지 출력
        */
        List<Integer> recvInputLayerIds = graph.getInputLayerIds(); // 현재 레이어가 어떤 레이어를 받는지.
        for(int recvId : recvInputLayerIds){
            int recvDim = LayerDimensionType.typeToDimensionType(layerType.get(recvId)).input_Dim();
            if(inputDim != recvDim && recvDim != 0 && inputDim != 0){
                /*mes.add(new DimensionError(
                        1, inputDim, recvDim, getErrorLineIdx(recvId),
                        String.format("""
                                input_layer outputDim[%d] : layer%d inputDim[%d] is Different.
                                ErrorLine %d
                                """,
                                inputDim, recvId, recvDim, getErrorLineIdx(recvId))
                ));*/
                mes.addAll(message.dimensionInputError(inputDim, recvDim, recvId));
                return mes;
            }
        }
        //----------------------- 일반레이어
        for(var layer : layers){
            //---------------------- 데이터 수집
            LayerDimensionType sendLayerType = LayerDimensionType.typeToDimensionType(layer.type);
            //---------------------- 수집된 데이터 연산
            for(int recvLayer_id : layer.next_ids){
                LayerDimensionType recvLayerType = LayerDimensionType.typeToDimensionType(layerType.get(recvLayer_id));
                int sendDim = sendLayerType.output_Dim();
                int recvDim = recvLayerType.input_Dim();
                /*recvLayer 중에 "Reshape" 포함 -> reshape 차원과 next_id의 차원 비교*/
                if(layer.type == LayerType.Reshape) {
                    // reshape의 차원 저장 --> target ...
                    List<Integer> targetShape = (List<Integer>) layer.options.get("target_shape");
                    if (!targetShape.isEmpty()) {
                        int Dimension = (int) targetShape.size() + 1;
                        layerDim.put(layer.id, Dimension);
                        sendDim = Dimension;
                    }
                }

                /*if(layer.type == LayerType.SimpleRNN || layer.type == LayerType.LSTM){
                        if(sendDim != recvDim) {
                        /*mes.add(new DimensionError(
                            recvLayer_id, sendDim, recvDim, getErrorLineIdx(recvLayer_id),
                            String.format("""
                                    Error : Block %d | %s
                                    layer%d SendDim[%d], layer%d receiveDim[%d] is Different.
                                    line %d
                                    """,
                                    recvLayer_id,recvLayerType,layer.id, sendDim, recvLayer_id, recvDim, getErrorLineIdx(recvLayer_id))
                        ));*
                            mes.addAll(message.dimensionDifferentError(recvLayer_id, recvLayerType, layer, sendDim, recvDim));
                            return mes;
                        }
                    }*/
                    /*// 다음 레이어의 차원 받아와서
                    Integer NextLayerDim = layerDim.get(recvLayer_id);
                    // 같은 지 비교
                    if(!Objects.equals(sendDim, NextLayerDim)) {
                        /*mes.add(new DimensionError(
                                recvLayer_id, sendDim, recvDim, getErrorLineIdx(recvLayer_id),
                                String.format("""
                                    Error : Block %d | %s
                                    layer%d : dimension of reshape is [%d], next layer are different.
                                              Recommendation to check the reshape parameter.
                                    line %d
                                    """,
                                        recvLayer_id, recvLayerType, layer.id, sendDim, getErrorLineIdx(recvLayer_id))
                        ));*
                        mes.addAll(message.dimensionReshapeError(recvLayer_id, recvLayerType, layer, sendDim, recvDim));
                        return mes;
                    }*/
                // ------------- 일반 레이어 끼리의 차원이 다를 때 ---------------
                else{
                    if (sendDim != recvDim && sendDim != 0 && recvDim != 0) {
                    /*mes.add(new DimensionError(
                            recvLayer_id, sendDim, recvDim, getErrorLineIdx(recvLayer_id),
                            String.format("""
                                    Error : Block %d | %s
                                    layer%d SendDim[%d], layer%d receiveDim[%d] is Different.
                                    line %d
                                    """,
                                    recvLayer_id,recvLayerType,layer.id, sendDim, recvLayer_id, recvDim, getErrorLineIdx(recvLayer_id))
                    ));*/
                        mes.addAll(message.dimensionDifferentError(recvLayer_id, recvLayerType, layer, sendDim, recvDim));
                        return mes;
                    }
                }
            }
        }
        return mes;
    }
}