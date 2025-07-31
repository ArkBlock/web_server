package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.InputType;
import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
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

    private final ModelGraph graph;

    public ValueErrorChecker(ModelConfig modelConfig, List<String> Codelines) {
        this.graph = new ModelGraph(modelConfig.layers);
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

        /// 내장된 데이터의 초기 데이터 값을 저장
        List<Integer> values = new ArrayList<>();
        switch (inputType) {
            case InputType.Mnist, InputType.FashionMnist -> values.add(28 * 28);
            case InputType.Cifar10 -> values.addAll(List.of(32, 32, 3));
            default -> values.addAll(List.of(0, 0));
        }

        /// pooling을 과도하게 할 경우, value가 손실되는 오류에 대해 메시지 보내주기
        for (LayerConfig layer : layers) {
            boolean isError = switch (layer.type) {
                case LayerType.Conv1D,
                     LayerType.Conv2D,
                     LayerType.Conv3D -> convWork(layer.options, layer.id, values);
                case LayerType.MaxPooling1D,
                     LayerType.AveragePooling1D,
                     LayerType.MaxPooling2D,
                     LayerType.AveragePooling2D,
                     LayerType.MaxPooling3D,
                     LayerType.AveragePooling3D -> poolWork(layer.options, layer.id, values);
                default -> DefaultWork(values, layer);
            };
            if (isError) {
                if (layer.id != layers.getLast().id) {
                    String msg = String.format("""
                                    Value Error.
                                    Error : Probably the value of the layer%d is zero.
                                    ErrorLine: %d,
                                    """,
                            layer.id, getErrorLineIdx(layer.id));

                    mes.add(new ValueError(layer.id, getErrorLineIdx(layer.id), msg));
                    return mes;
                }
                ///
                /// 마지막 레이어일 경우, 레이어ID가 아닌 output_layer로 보내주기
                else {
                    String msg = String.format(
                            """
                                    Value Error.
                                    Error : Probably the value of the output_layer is zero.
                                    ErrorLine: %d,
                                    """,
                            getErrorLineIdx(layers.getLast().id));
                    mes.add(new ValueError(layers.getLast().id, getErrorLineIdx(layers.getLast().id), msg));
                    return mes;
                }
            }
        }
        return mes;
    }

    private boolean convWork(Map<String, Object> options, int blockId, List<Integer> values) {
        List<Integer> value = (List<Integer>) options.get("kernel_size");
        List<Integer> strides = (List<Integer>) options.get("strides");
        Integer filters = (Integer) options.get("filters");

        String padding = (String) options.get("padding");

        boolean isError = false;
/*        if (values.size() != value.size()) {
            return true;
        }*/
        for (int i = 0; i < value.size(); i++) {
            //values.set(i, values.get(i) - value.get(i) + 1);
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
        return isError;
    }

    private boolean poolWork(Map<String, Object> options, int blockId, List<Integer> values) {
        List<Integer> value = (List<Integer>) options.get("pool_size");
        List<Integer> strides = (List<Integer>) options.get("strides");
        String padding = (String) options.get("padding");

        boolean isError = false;
        if (values.size() != value.size()) {
            return true;
        }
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
        return isError;
    }


    private boolean DefaultWork(List<Integer> values, LayerConfig layer) {
        LayerType type = layerTypeMap.get(layer.id);
        switch (type) {
            case LayerType.Dense:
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
                 */
                List<Integer> prevId = graph.getPrev(layer.id);
                int value = 1;
                    LayerType prevType = layerTypeMap.get(prevId.getFirst());
                    switch (prevType) {
                        case Conv1D, Conv2D, Conv3D:
                            for (int val : values) {
                                value *= val;
                            }
                            break;
                        default:
                            if (layer.id > 1) {
                                layer.id--;
                            }
                            break;
                    }
                    if (prevId.isEmpty()) {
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
    /*private boolean DefaultWork(List<Integer> values, LayerConfig layer , int __not_use__) {
            List<Integer> units = new ArrayList<>();

        LayerType type = layerTypeMap.get(layer.id);
        switch (type) {
            case LayerType.Dense:
                int unit = (int) layer.options.get("units");
                units.add(unit);
                valuesMap.put(layer.id, units);
                break;
            case LayerType.Flatten:
                // Flatten 레이어 타입에서 가장 가까운 상위 Convolution 에서 filters 값 가져오기
                *//*
                 * prevId로, Conv가 존재하는 지 확인.
                 * 만약 존재하지 않는다면, layer.id--
                 *//*
                List<Integer> typecheck = graph.getPrev(layer.id);
                for (int i = 0; i < typecheck.size(); i++) {
                    LayerType prevType = layerTypeMap.get(typecheck.get(i));
                    List<Integer> result = new ArrayList<>();
                    switch (prevType) {
                        case Conv1D, Conv2D, Conv3D:
                            int value = 1;
                            for (int val : values) {
                                value *= val;
                            }
                            result.clear();
                            result.add(value);
                            break;
                        default:
                            if (layer.id > 1) {
                                layer.id--;
                            }
                            break;
                    }
                    if (typecheck.isEmpty()) {
                        int value = 1;
                        for (int val : values) {
                            value *= val;
                        }
                        values.clear();
                        values.add(value);
                        valuesMap.put(layer.id, values);
                    }
                }
        }
        return false;
    }
}*/


// Conv2D psy
/*
 private boolean conv1dWork(Map<String, Object> options, int blockId, List<Integer> values) {
        String v = options.get("kernel_size").toString();
        int kernel_x = Integer.parseInt(v);

        int result_x = values.getFirst() - kernel_x + 1;
        valuesMap.put(blockId, List.of(result_x));
        return result_x <= 0;
    }

    private boolean conv2dWork(Map<String, Object> options, int blockId, List<Integer>values) {
        String v = options.get("kernel_size").toString();
        String[] value;

        if (v.contains("[") && v.contains("]")) {
            String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
            value = v1.split(",");
        } else {
            value = new String[]{v, v};
        }

        int kernel_x = Integer.parseInt(value[0]);
        int kernel_y = Integer.parseInt(value[1]);

        int result_x = values.getFirst() - kernel_x + 1;
        int result_y = values.getFirst()+1 - kernel_y + 1;

        valuesMap.put(blockId, List.of(result_x, result_y));
        return result_x <= 0 || result_y <= 0;
    }

    private boolean conv3dWork(Map<String, Object> options, int blockId, List<Integer> values) {
        String v = options.get("kernel_size").toString();

        String[] value;
        if(v.contains("[") && v.contains("]")) {
            String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
            value = v1.split(",");
        } else {
            value = new String[]{v, v, v};
        }

        int kernel_x = Integer.parseInt(value[0]);
        int kernel_y = Integer.parseInt(value[1]);
        int kernel_z = Integer.parseInt(value[2]);

        int result_x = values.getFirst() - kernel_x + 1;
        int result_y = values.getFirst()+1 - kernel_y + 1;
        int result_z = values.getFirst()+2 - kernel_z + 1;

        valuesMap.put(blockId, List.of(result_x, result_y, result_z));
        return result_x <= 0 || result_y <= 0 || result_z <= 0;
    }
 */

// Pooling etc.
/*private boolean Pool1dWork(Map<String, Object> options, int blockId, List<Integer> values) {
    String v = options.get("pool_size").toString();
    int pooling_x = Integer.parseInt(v);

    int result_x = values.getFirst() / pooling_x;
    valuesMap.put(blockId, List.of(result_x));
    return result_x <= 0;
}

private boolean Pool2dWork(Map<String, Object> options, int blockId, List<Integer> values) {
    String v = options.get("pool_size").toString();
    String[] value;

    if (v.contains("[") && v.contains("]")) {
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        value = v1.split(",");
    } else {
        value = new String[]{v, v};
    }
    int pooling_x = Integer.parseInt(value[0]);
    int pooling_y = Integer.parseInt(value[1]);

    int result_x = values.getFirst() / pooling_x;
    int result_y = values.getFirst()+1 / pooling_y;

    valuesMap.put(blockId, List.of(result_x, result_y));
    return result_x <= 0 || result_y <= 0;
}

private boolean Pool3dWork(Map<String, Object> options, int blockId, List<Integer> values) {
    String v = options.get("pool_size").toString();

    String[] value;
    if (v.contains("[") && v.contains("]")) {
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        value = v1.split(",");
    } else {
        value = new String[]{v, v, v};
    }
    int pooling_x = Integer.parseInt(value[0]);
    int pooling_y = Integer.parseInt(value[1]);
    int pooling_z = Integer.parseInt(value[2]);

    int result_x = values.getFirst() / pooling_x;
    int result_y = values.getFirst()+1 / pooling_y;
    int result_z = values.getFirst()+2 / pooling_z;

    valuesMap.put(blockId, List.of(result_x, result_y, result_z));
    return result_x <= 0 || result_y <= 0 || result_z <= 0;
}*/