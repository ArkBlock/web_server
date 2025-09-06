package net.bit41.blockdata.modeldto;

import net.bit41.blockdata.InputType;
import java.util.List;

public class InputConfig {
	public int id;
	public InputType type;
	public InputOptions options;
	public List<Integer> next_ids;
	/**
	 * TODO: 개선 필요
	 * width, height, channel 순서입니다. type이 Custom일 때만 존재합니다.
	 */
	public List<Integer> image_size;
}
