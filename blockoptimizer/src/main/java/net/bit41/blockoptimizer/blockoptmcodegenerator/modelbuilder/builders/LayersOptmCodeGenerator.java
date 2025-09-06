package net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.LayerConfig;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

import java.util.*;

public class LayersOptmCodeGenerator extends OptmCodeGenerator {

	private final ModelConfig modelConfig;
	private final ModelGraph modelGraph;
	private final Map<Integer , LayerConfig> layerConfigMap;
	private final Map<Integer , Boolean> isVisitMap;

	private final List<BlockCode> layerBlockCodes;
	//===========================================
	public LayersOptmCodeGenerator(ModelConfig modelConfig){
		super.code           = new BlockCode();
		this.modelConfig     = modelConfig;
		this.layerConfigMap  = new HashMap<>();
		this.isVisitMap      = new HashMap<>();
		this.modelGraph      = new ModelGraph(modelConfig.layers);
		this.layerBlockCodes = new ArrayList<>();

		initMaps();
		createCode();
	}
	private void initMaps(){
		for(LayerConfig layerConfig : modelConfig.layers){
			isVisitMap.put(layerConfig.id , false);
			layerConfigMap.put(layerConfig.id , layerConfig);
		}
	}
	//===========================================
	@Override
	protected void createCode() {
		for(int id : modelGraph.getInputLayerIds()){
			LayerOptmCodeGenerator layerOptmCodeGenerator = LayerOptmCodeGenerator(id);
			layerBlockCodes.add(layerOptmCodeGenerator.getCode());
			isVisitMap.put(id , true);
		}
		//------------------------------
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
		while(!searchIds.isEmpty()){
			int id = searchIds.poll();
			LayerOptmCodeGenerator layerCodeGenerator = LayerOptmCodeGenerator(id);
			if(!isVisitMap.get(id) && isAllVisit(id)) {
				layerBlockCodes.add(layerCodeGenerator.getCode());
				isVisitMap.put(id,true);
			} else {
				if(!isVisitMap.get(id)) {
					searchIds.add(id);
				}
			}
		}
		//------------------------------
		for(BlockCode layerBlockCode : layerBlockCodes){
			super.code.workCode += layerBlockCode.workCode;
		}
	}
	//===========================================
	private boolean isAllVisit(int id){
		List<Integer> ids = modelGraph.getPrev(id);
		for(int id_ : ids){
			if(isVisitMap.get(id_) == false){
				return false;
			}
		}
		return true;
	}
	private LayerOptmCodeGenerator LayerOptmCodeGenerator(int id){
		LayerOptmCodeGenerator layerCodeGenerator;
		if(modelGraph.getOutputLayerIds().contains(id))
			layerCodeGenerator = new LayerOptmCodeGenerator(
					layerConfigMap.get(id),
					"output_layer",
					modelGraph.getPrev(id));
		else {
			layerCodeGenerator = new LayerOptmCodeGenerator(
					layerConfigMap.get(id),
					String.format("layer%d", id),
					modelGraph.getPrev(id));
		}
		return layerCodeGenerator;
	}
}
