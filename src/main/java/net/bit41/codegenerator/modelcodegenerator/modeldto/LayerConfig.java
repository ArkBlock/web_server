package net.bit41.codegenerator.modelcodegenerator.modeldto;

import java.util.List;
import java.util.Map;
import net.bit41.codegenerator.modelcodegenerator.LayerType;

public class LayerConfig {
    public int id;
    public LayerType type;
    public Map<String, Object> options;
    public List<Integer> next_ids;
}