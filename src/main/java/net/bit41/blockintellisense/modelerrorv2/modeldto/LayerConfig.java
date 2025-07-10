package net.bit41.blockintellisense.modelerrorv2.modeldto;


import net.bit41.blockintellisense.modelerrorv2.LayerType;

import java.util.List;
import java.util.Map;

public class LayerConfig {
	public int id;
	public LayerType type;
	public Map<String, Object> options;
	public List<Integer> next_ids;
}
