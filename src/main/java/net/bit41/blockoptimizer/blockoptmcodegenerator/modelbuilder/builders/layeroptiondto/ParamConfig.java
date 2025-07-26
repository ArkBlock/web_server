package net.bit41.blockoptimizer.blockoptmcodegenerator.modelbuilder.builders.layeroptiondto;

import java.util.List;

public class ParamConfig {
	public String type;
	public Integer min;             // int 또는 float 둘 다 대응
	public Integer max;
	public Double minFloat;
	public Double maxFloat;
	public List<List<Integer>> choices;

	// Getter for unified access
	public boolean isCategorical() {
		return "categorical".equalsIgnoreCase(type);
	}

	@Override
	public String toString() {
		return "ParamConfig{" +
				"type='" + type + '\'' +
				", min=" + min +
				", max=" + max +
				", minFloat=" + minFloat +
				", maxFloat=" + maxFloat +
				", choices=" + choices +
				'}';
	}
}
