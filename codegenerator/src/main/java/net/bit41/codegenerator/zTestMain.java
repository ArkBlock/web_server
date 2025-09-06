package net.bit41.codegenerator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.*;
import net.bit41.blockdata.modeldto.*;

import java.util.List;

public class zTestMain {

    public static void main(String[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            ModelConfig modelConfig = mapper.readValue("""
                   {"version":1,"inputs":[{"id":1,"type":"cifar10","options":{},"next_ids":[2]}],"layers":[{"id":2,"type":"conv_2d","options":{"filters":64,"kernel_size":[3,3],"strides":[1,1],"padding":"same","activation":"relu"},"next_ids":[3]},{"id":3,"type":"batch_normalization","options":{"axis":1,"momentum":0.99,"epsilon":0.001,"center":true,"scale":true,"beta_initializer":"zeros","gamma_initializer":"ones"},"next_ids":[4]},{"id":4,"type":"activation","options":{"activation":"relu"},"next_ids":[5]},{"id":5,"type":"conv_2d","options":{"filters":64,"kernel_size":[3,3],"strides":[1,1],"padding":"same","activation":"relu"},"next_ids":[6]},{"id":6,"type":"batch_normalization","options":{"axis":1,"momentum":0.99,"epsilon":0.001,"center":true,"scale":true,"beta_initializer":"zeros","gamma_initializer":"ones"},"next_ids":[7]},{"id":7,"type":"activation","options":{"activation":"relu"},"next_ids":[8]},{"id":8,"type":"max_pooling_2d","options":{"pool_size":[2,2],"strides":[2,2],"padding":"valid"},"next_ids":[9]},{"id":9,"type":"dropout","options":{"rate":0.25,"seed":0},"next_ids":[10]},{"id":10,"type":"conv_2d","options":{"filters":128,"kernel_size":[3,3],"strides":[1,1],"padding":"same","activation":"relu"},"next_ids":[11]},{"id":11,"type":"batch_normalization","options":{"axis":1,"momentum":0.99,"epsilon":0.001,"center":true,"scale":true,"beta_initializer":"zeros","gamma_initializer":"ones"},"next_ids":[12]},{"id":12,"type":"activation","options":{"activation":"relu"},"next_ids":[13]},{"id":13,"type":"conv_2d","options":{"filters":128,"kernel_size":[3,3],"strides":[1,1],"padding":"same","activation":"relu"},"next_ids":[14]},{"id":14,"type":"batch_normalization","options":{"axis":1,"momentum":0.99,"epsilon":0.001,"center":true,"scale":true,"beta_initializer":"zeros","gamma_initializer":"ones"},"next_ids":[15]},{"id":15,"type":"activation","options":{"activation":"relu"},"next_ids":[16]},{"id":16,"type":"max_pooling_2d","options":{"pool_size":[2,2],"strides":[2,2],"padding":"valid"},"next_ids":[17]},{"id":17,"type":"dropout","options":{"rate":0.25,"seed":0},"next_ids":[18]},{"id":18,"type":"flatten","options":{},"next_ids":[19]},{"id":19,"type":"dense","options":{"units":512,"activation":"relu"},"next_ids":[20]},{"id":20,"type":"batch_normalization","options":{"axis":1,"momentum":0.99,"epsilon":0.001,"center":true,"scale":true,"beta_initializer":"zeros","gamma_initializer":"ones"},"next_ids":[21]},{"id":21,"type":"activation","options":{"activation":"relu"},"next_ids":[22]},{"id":22,"type":"dropout","options":{"rate":0.5,"seed":0},"next_ids":[23]},{"id":23,"type":"dense","options":{"units":10,"activation":"softmax"},"next_ids":[]}],"compile":{"optimizer":{"type":"adam","learning_rate":0.001},"loss":"sparse_categorical_crossentropy","metrics":["accuracy"]},"fit":{"epochs":10,"batch_size":128}}
                   """, ModelConfig.class);
            ModelCodeGenerator mcg = new ModelCodeGenerator(modelConfig);
            boolean isShowClient = false;
            List<String> codes;
            if(!isShowClient) {
                // ture = Show clientCode, false = Show ServerCode
                codes = mcg.createCodes(isShowClient);
            }
            else {
                codes = mcg.createCodes(isShowClient);
            }
            for(var code : codes){
                System.out.print(code);
            }
        }
        catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
