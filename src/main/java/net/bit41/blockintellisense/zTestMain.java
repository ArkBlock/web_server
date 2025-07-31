package net.bit41.blockintellisense;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.modeldto.ModelConfig;

public class zTestMain {

    public static void main(String[] args) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            ModelConfig modelConfig = objectMapper.readValue("""
                   {
                     "version": 1,
                     "inputs": [{ "id": 1, "type": "cifar100", "options": {}, "next_ids": [2] }],
                     "layers": [
                       { "id": 2, "type": "flatten", "options": {}, "next_ids": [3] },
                       {
                         "id": 3,
                         "type": "dense",
                         "options": { "units": 10, "activation": "relu" },
                         "next_ids": []
                       }
                     ],
                     "compile": {
                       "optimizer": "adam",
                       "loss": "sparse_categorical_crossentropy",
                       "metrics": ["accuracy"]
                     },
                     "fit": { "epochs": 10, "batch_size": 128 }
                   }
                   """, ModelConfig.class);
            String pythonCode =
            """
            from keras.models import Model
            from keras import layers
            layer2 = layers.Flatten()(input_layer)
            output_layer = layers.Dense(units=10 , activation="relu")(layer2)
            
            model = Model(inputs = input_layer , outputs = output_layer)
            model.compile(
                optimizer="adam",
                loss="sparse_categorical_crossentropy",
                metrics=["accuracy"]
            )
            model.fit(train_data ,train_label ,epochs=10 , batch_size=128, validation_split=0.2)
            """;
            ErrorManager em = new ErrorManager(modelConfig, pythonCode);
            ModelErrors msg = em.errorCheck();
            System.out.println(msg);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
