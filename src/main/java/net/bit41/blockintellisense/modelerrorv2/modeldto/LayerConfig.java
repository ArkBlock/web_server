package net.bit41.blockintellisense.modelerrorv2.modeldto;

import net.bit41.blockintellisense.modelerrorv2.LayerDimensionType;

import java.util.List;
import java.util.Map;

public class LayerConfig {
	public int id;
	public LayerDimensionType type;
	public Map<String, Object> options;
	public List<Integer> next_ids;
}
