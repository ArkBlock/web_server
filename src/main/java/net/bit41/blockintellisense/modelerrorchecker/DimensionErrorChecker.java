package net.bit41.blockintellisense.modelerrorchecker;

import net.bit41.blockintellisense.LayerDimensionType;
import net.bit41.blockintellisense.modelerror.DimensionError;
import net.bit41.blockintellisense.modelerror.ModelError;

import net.bit41.blockdata.modeldto.LayerConfig;

import javax.swing.text.html.parser.Parser;
import java.util.ArrayList;
import java.util.List;

public class DimensionErrorChecker extends ModelErrorChecker {
	private final List<LayerConfig> layers;


	public DimensionErrorChecker(List<LayerConfig> layers, List<String> Codelines){
		this.layers = layers;
		super.Codelines = Codelines;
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
							getErrorLineIdx(layers.get(i).id),
							String.format("""
									Dimension Error: %d layer output [%d]dim => next %d layer input[%d]dim
									%d Line, Error
									""",
									layers.get(i).id, cur_outputdim,
									layers.get(i+1).id, next_inputdim,
									getErrorLineIdx(layers.get(i).id))
							)
					);
				}
			}
		}
		return mes;
	}
}
