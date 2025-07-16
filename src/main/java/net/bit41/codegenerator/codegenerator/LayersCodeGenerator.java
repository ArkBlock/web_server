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
						"output_layer",
						null);
			else {
				layerCodeGenerator = new LayerCodeGenerator(
						layerConfigMap.get(id),
						String.format("layer%d", id),
						null);
			}
			layersBlockCodes.add(layerCodeGenerator.getCode());
			isVisit.put(id , true);
		}
		//--------------------------
		Queue<Integer> searchIds = new LinkedList<>();
		Queue<Integer> nextIds = new LinkedList<>(modelGraph.getInputLayerIds());
		Queue<Integer> temp = new LinkedList<>();
		while(!nextIds.isEmpty()){
			for(int id : nextIds){
				searchIds.addAll(modelGraph.getNext(id));
				temp.addAll(modelGraph.getNext(id));
			}
			nextIds.clear();
			nextIds.addAll(temp);
			temp.clear();
		}
		//--------------------------
		while(!searchIds.isEmpty()){
			int id = searchIds.poll();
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

			if(!isVisit.get(id) && isAllVisit(id)) {
				layersBlockCodes.add(layerCodeGenerator.getCode());
				isVisit.put(id,true);
			} else {
				if(!isVisit.get(id)) {
					searchIds.add(id);
				}
			}
		}

		super.code.importCode = layersBlockCodes.getFirst().importCode;
		for (var code : layersBlockCodes) {
			if (code != null && code.workCode != null)
				super.code.workCode += code.workCode + "\n";
		}
	}
	//===========================================
	private boolean isAllVisit(int id){
		List<Integer> ids = modelGraph.getPrev(id);
		for(int id_ : ids){
			if(isVisit.get(id_) == false){
				return false;
			}
		}
		return true;
	}
}
