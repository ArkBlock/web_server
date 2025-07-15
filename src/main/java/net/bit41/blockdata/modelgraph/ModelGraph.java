package net.bit41.blockdata.modelgraph;

import net.bit41.blockdata.modeldto.InputConfig;
import net.bit41.blockdata.modeldto.LayerConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelGraph {

	private final List<LayerConfig> layers;
	private final Map<Integer, LayerConfig> layerMap;
	private final Map<Integer, List<Integer>> nextMap;
	private final Map<Integer, List<Integer>> prevMap;
	private final Map<Integer, Integer> inDegree;

	public ModelGraph(List<LayerConfig> layers) {
		this.layers = layers;
		this.layerMap = new HashMap<>();
		this.nextMap = new HashMap<>();
		this.prevMap = new HashMap<>();
		this.inDegree = new HashMap<>();

		buildGraph();
	}

	private void buildGraph() {
		for (LayerConfig layer : layers) {
			layerMap.put(layer.id, layer);
			nextMap.putIfAbsent(layer.id, new ArrayList<>());
			prevMap.putIfAbsent(layer.id, new ArrayList<>());
			inDegree.putIfAbsent(layer.id, 0);

			for (int nextId : layer.next_ids) {
				nextMap.computeIfAbsent(layer.id, k -> new ArrayList<>()).add(nextId);
				prevMap.computeIfAbsent(nextId, k -> new ArrayList<>()).add(layer.id);
				inDegree.put(nextId, inDegree.getOrDefault(nextId, 0) + 1);
			}
		}
	}

	public LayerConfig getLayer(int id) {
		return layerMap.get(id);
	}

	public List<Integer> getNext(int id) {
		return nextMap.getOrDefault(id, List.of());
	}

	public List<Integer> getPrev(int id) {
		return prevMap.getOrDefault(id, List.of());
	}

	public int getInDegree(int id) {
		return inDegree.getOrDefault(id, 0);
	}

	public List<Integer> getInputLayerIds() {
		return layers.stream()
				.map(l -> l.id)
				.filter(id -> getInDegree(id) == 0)
				.toList();
	}

	public List<Integer> getOutputLayerIds() {
		return layers.stream()
				.map(l -> l.id)
				.filter(id -> getNext(id).isEmpty())
				.toList();
	}

	public List<LayerConfig> getAllLayers() {
		return layers;
	}
}
