package net.bit41.blockdata.modeldto;

import net.bit41.blockdata.InputType;
import java.util.List;

public class InputConfig {
	public int id;
	public InputType type;
	public InputOptions options;
	public List<Integer> next_ids;
}
