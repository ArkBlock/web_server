package net.bit41.blockintellisense.modelerrorv2.modelerrorchecker;

import net.bit41.blockintellisense.modelerrorv2.LayerDimensionType;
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
			int next_inputdim = LayerDimensionType.typeToDimensionType(layers.get(i+1).type).input_Dim();
			int cur_outputdim = LayerDimensionType.typeToDimensionType(layers.get(i).type).output_Dim();
			if(next_inputdim != 0) {
				if(cur_outputdim!= next_inputdim){
					mes.add(new DimensionError(
							layers.get(i).id,
							cur_outputdim,
							next_inputdim,
							String.format("""
									Dimension Error: %d layer output [%d]dim => next %d layer input[%d]dim
									""",
									layers.get(i).id, cur_outputdim,
									layers.get(i+1).id,next_inputdim)
							)
					);
				}
			}
		}
		return mes;
	}
}
