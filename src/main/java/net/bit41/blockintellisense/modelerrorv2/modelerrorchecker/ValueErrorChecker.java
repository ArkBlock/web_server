package net.bit41.blockintellisense.modelerrorv2.modelerrorchecker;

import net.bit41.blockintellisense.modelerrorv2.LayerType;
import net.bit41.blockintellisense.modelerrorv2.modeldto.LayerConfig;
import net.bit41.blockintellisense.modelerrorv2.modelerror.ModelError;
import net.bit41.blockintellisense.modelerrorv2.modelerror.ValueError;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// 값을 확인했어 ex) activation : "relu"
//                 units      : 512


public class ValueErrorChecker extends ModelErrorChecker{

    private final List<LayerConfig> layers;
    public ValueErrorChecker(List<LayerConfig> layers){ this.layers = layers; }


    @Override
    public List<ModelError> check() {
        List<ModelError> mes = new ArrayList<>();
        int[] values = new int[]{32, 32};

            for (var layer : layers) {
                boolean isError = false;
                switch (layer.type) {
                    case LayerType.Conv1D:
                        isError = conv1dWork(layer.options, values);
                        break;
                    case LayerType.Conv2D:
                        isError = conv2dWork(layer.options, values);
                        break;
                    case LayerType.Conv3D:
                        isError = conv3dWork(layer.options, values);
                        break;
                    case LayerType.MaxPooling1D:
                        maxPool1dWork(layer.options, values);
                        break;
                    case LayerType.MaxPooling2D:
                        isError = maxPool2dWork(layer.options, values);
                        break;
                    case LayerType.MaxPooling3D:
                        isError = maxPool3dWork(layer.options, values);
                        break;
                }
                if (isError) {
                    String msg = String.format("value Error : probably the value of the %d layer is zero.", layer.id);
                    mes.add(new ValueError(layer.id, msg));
                }
            }
            return mes;
    }

    public boolean conv1dWork(Map<String,Object> options , int[] values){
        List<ModelError> mes = new ArrayList<>();
        //System.out.println(options.get("kernel_size"));
        String v = options.get("kernel_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int kernel_x = Integer.parseInt(value[0]);

        int result_x = values[0] - kernel_x + 1;

        if(result_x > 0){
            return false;
        }
        else{

            return true;
        }
    }

    public boolean conv2dWork(Map<String,Object> options , int[] values){
        List<ModelError> mes = new ArrayList<>();
        //System.out.println(options.get("kernel_size"));
        String v = options.get("kernel_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int kernel_x = Integer.parseInt(value[0]);
        int kernel_y = Integer.parseInt(value[1]);

        int result_x = values[0] - kernel_x + 1;
        int result_y = values[0] - kernel_y + 1;

        if(result_x > 0 && result_y > 0){
            return false;
        }
        else{

            return true;
        }
    }

    public boolean conv3dWork(Map<String,Object> options , int[] values){
        List<ModelError> mes = new ArrayList<>();
        //System.out.println(options.get("kernel_size"));
        String v = options.get("kernel_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int kernel_x = Integer.parseInt(value[0]);
        int kernel_y = Integer.parseInt(value[1]);
        int kernel_z = Integer.parseInt(value[2]);

        int result_x = values[0] - kernel_x + 1;
        int result_y = values[0] - kernel_y + 1;
        int result_z = values[0] - kernel_z + 1;

        if(result_x > 0 && result_y > 0 && result_z > 0){
            return false;
        }
        else{

            return true;
        }
    }

    public boolean maxPool1dWork(Map<String,Object> options , int[] values) {
        List<ModelError> mes = new ArrayList<>();

        String v = options.get("pool_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int pooling_x = Integer.parseInt(value[0]);

        int result_x = values[0] / pooling_x;

        if (result_x > 0) {
            return false;
        } else {
            return true;
        }
    }

    public boolean maxPool2dWork(Map<String,Object> options , int[] values) {
        List<ModelError> mes = new ArrayList<>();

        String v = options.get("pool_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int pooling_x = Integer.parseInt(value[0]);
        int pooling_y = Integer.parseInt(value[1]);

        int result_x = values[0] / pooling_x;
        int result_y = values[1] / pooling_y;

        if (result_x > 0 && result_y > 0) {
            return false;
        } else {
            return true;
        }
    }

    public boolean maxPool3dWork(Map<String,Object> options , int[] values) {
        List<ModelError> mes = new ArrayList<>();

        String v = options.get("pool_size").toString();
        String v1 = v.replace("[", "").replace("]", "").replace(" ", "");
        String[] value = v1.split(",");
        int pooling_x = Integer.parseInt(value[0]);
        int pooling_y = Integer.parseInt(value[1]);
        int pooling_z = Integer.parseInt(value[2]);

        int result_x = values[0] / pooling_x;
        int result_y = values[1] / pooling_y;
        int result_z = values[2] / pooling_z;

        if (result_x > 0 && result_y > 0 && result_z > 0) {
            return false;
        } else {
            return true;
        }
    }
}
