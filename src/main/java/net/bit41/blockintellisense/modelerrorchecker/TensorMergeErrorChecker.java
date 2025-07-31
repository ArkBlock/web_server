package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockintellisense.modelerror.ModelError;
import net.bit41.blockintellisense.modelerror.TensorMergeError;

import java.util.*;

public class TensorMergeErrorChecker extends ModelErrorChecker {
	private final Map<Integer, List<Integer>> valuesMap;
	private final List<LayerConfig> layers;

	private final ModelGraph graph;

	public TensorMergeErrorChecker(ModelConfig modelConfig, List<String> Codelines , Map<Integer, List<Integer>> valuesMap) {
		this.graph = new ModelGraph(modelConfig.layers);
		this.layers = modelConfig.layers;
		super.Codelines = Codelines;
		this.valuesMap = valuesMap;
	}

	@Override
	public List<ModelError> check() {
		List<ModelError> mes = new ArrayList<>();

		for (int i = graph.getInputLayerIds().size(); i < layers.size(); i++) {
			LayerConfig layer = layers.get(i);
			List<Integer> prevIds = graph.getPrev(layer.id);
			/* layer.add, 들어오는 두 값이 같은 벡터 차원인지 확인
			 * ex) A의 이미지 크기(3*3), B의 이미지 크기(3*3)라면 오류 메시지 전송 X
			 */
			if (prevIds.size() > 1) {
				for (int id : prevIds) {
					int errorLine = getErrorLineIdx(layer.id);
					List<Integer>curValue = valuesMap.get(id);
					List<Integer>stdvalue = valuesMap.get(prevIds.getFirst());
					if (!Objects.equals(valuesMap.get(id), valuesMap.get(prevIds.getFirst()))) {
						mes.add(new TensorMergeError(layer.id, prevIds, errorLine,
						String.format(
						"""
						TensorDimension Error.
						Error layer%d : The tensor dimensions of the incoming layers are different.
						PrevLayer : %s
						CodeLine %d
						"""
						, layer.id, prevIds, errorLine-1)
						));
						return mes;
					}
				}
			}
		}
		return mes;
	}
}
