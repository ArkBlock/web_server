package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.blockdata.BlockCode;

import java.util.*;

public class LayersCodeGenerator extends CodeGenerator {

	private final List<LayerConfig> layers;
	private final Map<Integer, LayerConfig> layerConfigMap;
	private final List<BlockCode> layersBlockCodes;
	private final int inputid;
	private Map<Integer , Boolean> isVisit;

	private final ModelGraph modelGraph;

	public LayersCodeGenerator(List<LayerConfig> layers , int inputid) {
		this.layers = layers;
		this.inputid = inputid;
		initVisit();
		modelGraph = new ModelGraph(layers);
		super.code = new BlockCode();
		super.code.workCode = "";
		this.layerConfigMap = new HashMap<>();
		this.layersBlockCodes = new ArrayList<>();
		setLayerConfigMap();
		createLayersCode();
	}
	public BlockCode getCode(){
		return super.code;
	}

	//===========================================
	private void setLayerConfigMap() {
		for(LayerConfig layerConfig : layers){
			layerConfigMap.put(layerConfig.id, layerConfig);
		}
	}
	private void initVisit() {
		isVisit = new HashMap<>();
		for(var layer : layers){
			isVisit.put(layer.id , false);
		}
	}
	//===========================================

	private void createLayersCode(){
		for(int id : modelGraph.getInputLayerIds()){
			LayerCodeGenerator layerCodeGenerator;
			if(modelGraph.getOutputLayerIds().contains(id))
				layerCodeGenerator = new LayerCodeGenerator(
						layerConfigMap.get(id),
						"output_layer");
			else {
				layerCodeGenerator = new LayerCodeGenerator(
						layerConfigMap.get(id),
						String.format("layer%d", id));
			}
			layersBlockCodes.add(layerCodeGenerator.getCode());
		}
		//--------------------------
		Queue<Integer> searchIds = new LinkedList<>();
		for(int id: modelGraph.getInputLayerIds()){
			searchIds.addAll(createLayersCode(modelGraph.getNext(id)));
		}
		//--------------------------
		for(int id : searchIds){
			LayerCodeGenerator layerCodeGenerator;
			if(modelGraph.getOutputLayerIds().contains(id))
				layerCodeGenerator = new LayerCodeGenerator(
						layerConfigMap.get(id),
						"output_layer",
						modelGraph.getPrev(id));
			else {
				layerCodeGenerator = new LayerCodeGenerator(
						layerConfigMap.get(id),
						String.format("layer%d", id),
						modelGraph.getPrev(id));
			}
			if(!isVisit.get(id)) {
				layersBlockCodes.add(layerCodeGenerator.getCode());
				isVisit.remove(id);
				isVisit.put(id,true);
			}
		}
		super.code.importCode = layersBlockCodes.getFirst().importCode;
		for(var code : layersBlockCodes){
			super.code.workCode += code.workCode + "\n";
		}
	}

	private Queue<Integer> createLayersCode(List<Integer> ids){
		Queue<Integer> searchIds = new LinkedList<>(ids);
		for(int id: ids){
			searchIds.addAll(createLayersCode(modelGraph.getNext(id)));
		}
		return searchIds;
	}
}
