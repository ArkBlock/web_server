package net.bit41.blockintellisense.errorchecker.dimensionerrorcheck;

import net.bit41.blockintellisense.errorchecker.modeldto.LayerConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DimensionErrorCheck {

	List<Integer> layerInputDims;
	List<Integer> layerOutputDims;
	//----------------------------------------------
	public DimensionErrorCheck(List<LayerConfig> layers){
		layerInputDims = new ArrayList<>();
		layerOutputDims = new ArrayList<>();
		for(var layer : layers) {
			layerInputDims.add(layer.type.input_Dim());
			layerOutputDims.add(layer.type.output_Dim());
		}
	}
	public String check(){
		if(layerInputDims.size() != layerOutputDims.size()){
			return "Information was misrepresented";
		}
		for(int i = 0; i < layerInputDims.size()-1; i++){
			if(layerOutputDims.get(i)!=0){
				if(!Objects.equals(layerOutputDims.get(i), layerInputDims.get(i + 1))){
					return String.format("""
							The dimensions of the %d th layer and the %d th layer do not match.
							Dimension of the %d th layer: %d
							Dimension of the %d th layer: %d
							""",i,i+1,i,layerOutputDims.get(i),i+1,layerInputDims.get(i + 1)
					);
				}
			}
		}
		return null;
	}
}
