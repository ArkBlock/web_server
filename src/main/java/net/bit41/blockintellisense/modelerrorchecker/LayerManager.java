package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.LayerType;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modelgraph.ModelGraph;

import java.util.*;

public class LayerManager {
    private final Map<Integer, List<Integer>> valuesMap;
    private final ModelGraph graph;
    private Map<Integer, LayerType> layerTypeMap;

    public LayerManager(List<LayerConfig> layers, Map<Integer, List<Integer>> valuesMap, Map<Integer, LayerType> layerTypeMap){
        this.valuesMap = valuesMap;
        this.graph = new ModelGraph(layers);
        this.layerTypeMap = layerTypeMap;
    }

    public boolean zeroPaddingWork(Map<String, Object> options, int blockId) {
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

    public boolean equalValueWork(int blockId) {
        List<Integer> prevIds = graph.getPrev(blockId);
        List<Integer> value = valuesMap.get(prevIds.getFirst());

        valuesMap.put(blockId, value);
        return false;
    }

    public boolean reshapeWork(Map<String, Object> options, int blockId) {
        List<Integer> curValues = (List<Integer>) options.get("target_shape");
        valuesMap.put(blockId, curValues);

        return false;
    }

    public boolean upSamplingWork(Map<String, Object> options, int blockId){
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

    public boolean convWork(Map<String, Object> options, int blockId) {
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

    public boolean poolWork(Map<String, Object> options, int blockId) {
        List<Integer> value = (List<Integer>)options.get("pool_size");
        List<Integer> strides = (List<Integer>)options.get("strides");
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

    public boolean rnnWork(LayerConfig layer){
        List<Integer> units = new ArrayList<>();

        int unit = (int) layer.options.get("units");

        units.add(unit);
        valuesMap.put(layer.id, units);

        return false;
    }

    public boolean DefaultWork(LayerConfig layer) {
        LayerType type = layerTypeMap.get(layer.id);

        List<Integer> prevValues = getprevValues(layer.id);
        if (prevValues == null) {
            return true;
        } else {
            List<Integer> values = new ArrayList<>(prevValues);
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
}
