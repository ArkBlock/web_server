package net.bit41.blockintellisense.modelerrorv2.modeldto;


import java.util.List;

public class ModelConfig {
	public int version;
	public List<InputConfig> inputs;
	public List<LayerConfig> layers;
	public CompileConfig compile;
	public TrainConfig fit;
}
