package net.bit41.arkmanager;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockintellisense.ModelErrors;
import net.bit41.blockdata.modelcode.ModelCode;

public class zTestMain {
    public static void main(String[] args) {
        String json = """
                {"version":1,"inputs":[{"id":1,"type":"cifar10","options":{},"next_ids":[2]}],"layers":[{"id":2,"type":"conv_2d","options":{"filters":176,"kernel_size":[7,7],"strides":[1,1],"padding":"valid","data_format":"channels_last","dilation_rate":[1,1],"groups":1,"activation":"relu"},"next_ids":[3]},{"id":3,"type":"conv_2d","options":{"filters":10000,"kernel_size":[3,3],"strides":[1,1],"padding":"valid","data_format":"channels_last","dilation_rate":[1,1],"groups":1,"activation":"relu"},"next_ids":[4]},{"id":4,"type":"max_pooling_2d","options":{"pool_size":[1,1],"strides":[2,2],"padding":"valid","data_format":"channels_last"},"next_ids":[5]},{"id":5,"type":"conv_2d","options":{"filters":1,"kernel_size":[1,1],"strides":[1,1],"padding":"valid","data_format":"channels_last","dilation_rate":[1,1],"groups":1,"activation":"relu"},"next_ids":[6]},{"id":6,"type":"conv_2d","options":{"filters":1,"kernel_size":[1,1],"strides":[1,1],"padding":"valid","data_format":"channels_last","dilation_rate":[1,1],"groups":1,"activation":"relu"},"next_ids":[7]},{"id":7,"type":"max_pooling_2d","options":{"pool_size":[2,2],"strides":[2,2],"padding":"valid","data_format":"channels_last"},"next_ids":[8]},{"id":8,"type":"flatten","options":{},"next_ids":[9]},{"id":9,"type":"dense","options":{"units":100,"activation":"relu"},"next_ids":[10]},{"id":10,"type":"dense","options":{"units":10,"activation":"softmax"},"next_ids":[]}],"compile":{"optimizer":"adam","loss":"sparse_categorical_crossentropy","metrics":["accuracy"]},"fit":{"epochs":10,"batch_size":32}}	
                """;


        try{
            ObjectMapper objectMapper = new ObjectMapper();
            ModelConfig modelConfig = objectMapper.readValue(json, ModelConfig.class);

            ArkManager arkManager = new ArkManager();
//            System.out.println("Client Code");
//            ModelCode modelCodeClient = arkManager.getClientModelCode(modelConfig , CodeLang.Keras);
//            System.out.println(modelCodeClient.getCode());

            System.out.println("Train Code");
            ModelCode modelCodeTrain = arkManager.getOptimizerCode(modelConfig , CodeLang.Keras);
            System.out.println(modelCodeTrain.getCode());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}