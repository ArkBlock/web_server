package net.bit41.blockdata.modeldto;

import java.util.List;

public class MetadataConfig {
    public String name;
    public String description;
    public Camera camera;
    public List<BlockPos> block_pos;
    public List<Integer> optimized_blocks;

    public static class Camera {
        public List<Float> pos;
        public float zoom;
    }

    public static class BlockPos {
        public int id;
        public List<Float> pos;
    }
}
