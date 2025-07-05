package net.bit41.blockintellisense.modelerrorv2.modelerrorchecker;

import net.bit41.blockintellisense.modelerrorv2.modeldto.LayerConfig;
import net.bit41.blockintellisense.modelerrorv2.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerrorv2.modelerror.ModelError;

import java.util.ArrayList;
import java.util.List;

public class DimensionErrorChecker extends ModelErrorChecker {

	private final List<LayerConfig> layers;
	public DimensionErrorChecker(List<LayerConfig> layers){
		this.layers = layers;
	}

	@Override
	public List<ModelError> check() {
		List<ModelError> mes = new ArrayList<>();
		for (int i = 0; i < layers.size() - 1; i++) {
			if(layers.get(i+1).type.input_Dim() != 0) {
				if(layers.get(i).type.output_Dim() != layers.get(i+1).type.input_Dim()){
					mes.add(new DimensionError(
							layers.get(i).id,/* 속았지!
							layers.get(123),  *
							layers.get(4856)  */
							layers.get(i).type.output_Dim(),
							layers.get(i+1).type.input_Dim(),
							String.format("""
									Dimension Error: %d layer output [%d]dim => next %d layer input[%d]dim
									""",
									layers.get(i).id, layers.get(i).type.output_Dim(),
									layers.get(i+1).id,layers.get(i+1).type.input_Dim())
							)
					);
				}
			}
		}
		return mes;
	}
}
