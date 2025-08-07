package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.InputType;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockintellisense.ErrorManager;
import net.bit41.blockintellisense.modelerror.*;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.modelgraph.ModelGraph;

import java.util.*;

public class ValueErrorChecker extends ModelErrorChecker {

    private final List<LayerConfig> layers;
    private final List<InputConfig> inputs;
    private Map<Integer, LayerType> layerTypeMap; // id -> type
    private final Map<Integer, List<Integer>> valuesMap; // id -> value
    private final ModelConfig modelConfig;

    public ValueErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.modelConfig = modelConfig;
        this.layers = modelConfig.layers;
        this.inputs = modelConfig.inputs;
        this.valuesMap = new HashMap<>();
        super.Codelines = Codelines;
        initLayerTypeMap();
    }

    public Map<Integer, List<Integer>> getValueMap() {
        return valuesMap;
    }

    private void initLayerTypeMap() {
        layerTypeMap = new HashMap<>();
        for (var layerConfig : layers) {
            layerTypeMap.put(layerConfig.id, layerConfig.type);
        }
    }

    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();
        InputType inputType = inputs.getFirst().type;
        LayerManager layermanager = new LayerManager(layers, valuesMap, layerTypeMap);

        /// 내장된 데이터의 초기 데이터 값을 저장

        List<Integer> values = new ArrayList<>();
        switch (inputType) {
            case InputType.Mnist, InputType.FashionMnist -> values.addAll(List.of(28, 28, 1));
            case InputType.Cifar10, InputType.Cifar100 -> values.addAll(List.of(32, 32, 3));
            case InputType.Custom -> {
                if(modelConfig.inputs.getFirst().image_size != null){
                    int width = modelConfig.inputs.getFirst().image_size.get(0);
                    int height = modelConfig.inputs.getFirst().image_size.get(1);
                    int channel = modelConfig.inputs.getFirst().image_size.get(2);

                    values.addAll(List.of(width, height, channel));
                }
            }
            default -> values.addAll(List.of(0, 0));
        }
        valuesMap.put(1, values);
        /// pooling을 과도하게 할 경우, value가 손실되는 오류에 대해 메시지 보내주기
        for (LayerConfig layer : layers) {
            boolean isError = switch (layer.type) {
                case LayerType.Conv1D,
                     LayerType.Conv2D,
                     LayerType.Conv3D,
                     LayerType.SeparableConv1D,
                     LayerType.SeparableConv2D -> layermanager.convWork(layer.options, layer.id);
                case LayerType.MaxPooling1D,
                     LayerType.AveragePooling1D,
                     LayerType.MaxPooling2D,
                     LayerType.AveragePooling2D,
                     LayerType.MaxPooling3D,
                     LayerType.AveragePooling3D -> layermanager.poolWork(layer.options, layer.id);
                case LayerType.ZeroPadding1D,
                     LayerType.ZeroPadding2D,
                     LayerType.ZeroPadding3D -> layermanager.zeroPaddingWork(layer.options, layer.id);
                case LayerType.UpSampling1D,
                     LayerType.UpSampling2D,
                     LayerType.UpSampling3D -> layermanager.upSamplingWork(layer.options, layer.id);
                case LayerType.Reshape -> layermanager.reshapeWork(layer.options, layer.id);
                case LayerType.Activation,
                     LayerType.Dropout,
                     LayerType.BatchNormalization -> layermanager.equalValueWork(layer.id);
                case LayerType.SimpleRNN, LayerType.LSTM -> layermanager.rnnWork(layer);
                default -> layermanager.DefaultWork(layer);
            };
            if (isError) {
                ErrorMessageManager message = new ErrorMessageManager(this);
                if(layer.type == LayerType.Activation || layer.type == LayerType.Dropout || layer.type == LayerType.BatchNormalization){
                    /*String msg = String.format("""
                                    Value Error.
                                    Error : layer%d | %s Layer value is different from the next layer's value.
                                                      Recommendation to check the %s Layer.
                                    ErrorLine: %d,
                                    """,
                            layer.id, layer.type, layer.type, getErrorLineIdx(layer.id));
                    mes.add(new ValueError(layer.id, getErrorLineIdx(layer.id), msg));*/
                    mes.addAll(message.valueEqualError(layer));
                    return mes;
                }
                if (layer.type == LayerType.Reshape) {
                    /*String msg = String.format("""
                                    Value Error.
                                    Error : layer%d | Reshape's value is different from the next layer's value.
                                                      Recommendation to check the reshape parameter.
                                    ErrorLine: %d,
                                    """,
                            layer.id, getErrorLineIdx(layer.id));
                    mes.add(new ValueError(layer.id, getErrorLineIdx(layer.id), msg));
                    */
                    mes.addAll(message.valueReshapeError(layer));
                    return mes;
                }
                if (layer.id != layers.getLast().id) {
                    /*String msg = String.format("""
                                    Value Error.
                                    Error : Probably the value of the layer%d is zero.
                                    ErrorLine: %d,
                                    """,
                            layer.id, getErrorLineIdx(layer.id));
                    mes.add(new ValueError(layer.id, getErrorLineIdx(layer.id), msg));*/
                    mes.addAll(message.valueZeroError(layer));
                    return mes;
                }
                ///
                /// 마지막 레이어일 경우, 레이어ID가 아닌 output_layer로 보내주기
                else {
                    /*String msg = String.format(
                            """
                                    Value Error.
                                    Error : Probably the value of the output_layer is zero.
                                    ErrorLine: %d,
                                    """,
                            getErrorLineIdx(layers.getLast().id));
                    mes.add(new ValueError(layers.getLast().id, getErrorLineIdx(layers.getLast().id), msg));*/
                    mes.addAll(message.valueLastLayerError(layers));
                    return mes;
                }
            }
        }
        return mes;
    }

    /*
    private boolean zeroPaddingWork(Map<String, Object> options, int blockId) {
        List<Integer> value = (List<Integer>) options.get("padding");

        boolean isError = false;
        List<Integer> prevValues = getprevValues(blockId);
        if (prevValues == null) {
            isError = true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
            for (int i = 0; i < value.size(); i++) {
                values.set(i, values.get(i) + value.get(i));
            }
            for (Integer result : values) {
                isError = isError || (result <= 0);
            }
            List<Integer> saveval = new ArrayList<>(values);
            valuesMap.put(blockId, saveval);
        }
        return isError;
    }

    private boolean equalValueWork(int blockId) {
        List<Integer> prevIds = graph.getPrev(blockId);
        List<Integer> value = valuesMap.get(prevIds.getFirst());

        valuesMap.put(blockId, value);
        return false;
    }

    private boolean reshapeWork(Map<String, Object> options, int blockId) {
        List<Integer> curValues = (List<Integer>) options.get("target_shape");
        valuesMap.put(blockId, curValues);

        if (curValues != null) {

            // reshape value 계산
            int reshapeValue = 1;
            for (int val : curValues) {
                reshapeValue *= val;
            }
            // 다음 레이어의 value 계산
            List<Integer> NextValue = valuesMap.get(blockId);
            int NextLayerValue = 1;
            for (int val : NextValue) {
                NextLayerValue *= val;
            }
            // value 값 계산
            if (reshapeValue == NextLayerValue) {
                return true;
            }
        }
        return false;
    }

    private boolean upSamplingWork(Map<String, Object> options, int blockId){
        List<Integer> value = (List<Integer>) options.get("size");

        boolean isError = false;
        List<Integer> prevValues = getprevValues(blockId);
        if (prevValues == null) {
            isError = true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
            for (int i = 0; i < value.size(); i++) {
                    values.set(i,  values.get(i) * value.get(i));
                }
            for (Integer result : values) {
                isError = isError || (result <= 0);
            }
            List<Integer> saveval = new ArrayList<>(values);
            valuesMap.put(blockId, saveval);
        }
        return isError;
    }

    private boolean convWork(Map<String, Object> options, int blockId) {
        List<Integer> value = (List<Integer>) options.get("kernel_size");
        List<Integer> strides = (List<Integer>) options.get("strides");
        Integer filters = (Integer) options.get("filters");
        String padding = (String) options.get("padding");

        boolean isError = false;
        List<Integer> prevValues = getprevValues(blockId);
        if (prevValues == null) {
            isError = true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
            for (int i = 0; i < value.size(); i++) {
                if (Objects.equals(padding, "valid")) {
                    values.set(i, ((values.get(i) - value.get(i)) / strides.get(i)) + 1);
                } else if (Objects.equals(padding, "same")) {
                    values.set(i, values.get(i) / strides.get(i));
                }
            }
            values.set(values.size() - 1, filters);
            for (Integer result : values) {
                isError = isError || (result <= 0);
            }
            List<Integer> saveval = new ArrayList<>(values);
            valuesMap.put(blockId, saveval);
        }
        return isError;
    }

    private boolean poolWork(Map<String, Object> options, int blockId) {
        List<Integer> value = (List<Integer>) options.get("pool_size");
        List<Integer> strides = (List<Integer>) options.get("strides");
        String padding = (String) options.get("padding");

        boolean isError = false;
        List<Integer> prevValues = getprevValues(blockId);
        if (prevValues == null) {
            isError = true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
            for (int i = 0; i < value.size(); i++) {
                //values.set(i, values.get(i) / value.get(i));
                if (Objects.equals(padding, "valid")) {
                    values.set(i, ((values.get(i) - value.get(i)) / strides.get(i)) + 1);
                } else if (Objects.equals(padding, "same")) {
                    values.set(i, values.get(i) / strides.get(i));
                }
            }
            for (Integer result : values) {
                isError = isError || (result <= 0);
            }
            List<Integer> saveval = new ArrayList<>(values);
            valuesMap.put(blockId, saveval);
        }
        return isError;
    }

    private boolean DefaultWork(LayerConfig layer) {
        LayerType type = layerTypeMap.get(layer.id);

        List<Integer> prevValues = getprevValues(layer.id);
        if (prevValues == null) {
            return true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
            switch (type) {
                case LayerType.Dense, LayerType.LSTM, LayerType.SimpleRNN:
                    List<Integer> units = new ArrayList<>();

                    int unit = (int) layer.options.get("units");

                    units.add(unit);
                    valuesMap.put(layer.id, units);
                    break;
                case LayerType.Flatten:
                    /* Flatten 레이어 타입에서 가장 가까운 상위 Convolution 에서 filters 값 가져오기
                     *
                     * prevId로, Conv가 존재하는 지 확인.
                     * 만약 존재하지 않는다면, layer.id--
                     *
                    List<Integer> prevIds = graph.getPrev(layer.id);
                    int value = 1;
                    for (int val : values) {
                        value *= val;
                    }
                    if (prevIds.isEmpty()) {
                        value = 1;
                        for (int val : values) {
                            value *= val;
                        }
                    }
                    values.clear();
                    values.add(value);
                    List<Integer> saveval = new ArrayList<>(values);
                    valuesMap.put(layer.id, saveval);
            }
            return false;
        }
    }

    private List<Integer> getprevValues(int id) {
        int prevId = graph.getInputLayerIds()
                .contains(id) ? 1 : graph.getPrev(id).getFirst();
        return valuesMap.get(prevId);
    }
    */
}