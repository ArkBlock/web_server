package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockdata.modelgraph.ModelGraph;
import net.bit41.blockintellisense.modelerror.ModelError;
import java.util.List;

public abstract class ModelErrorChecker {

	protected List<String> Codelines;

	public abstract List<ModelError> check();


	public int getErrorLineIdx(int blockid){
		for(int i = 0; i < Codelines.size(); i++){
			if (Codelines.get(i).contains(String.format("layer%d", blockid))) {
				return i+1;
			}
			else if (Codelines.get(i).contains(String.format("output_layer", blockid))) {
				return i+1;
			}
		}
		return -1;
	}
}
