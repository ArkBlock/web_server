package net.bit41.blockdata.modeldto;

import java.util.List;

public class MetadataConfig {
    public String name;
    public String description;
    public List<Float> camera_pos;
    public float camera_zoom;
    public List<BlockPos> block_pos;

    public static class BlockPos {
        public int id;
        public List<Float> pos;
    }
}
