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
                     "inputs": [{ "id": 1, "type": "cifar10", "options": {}, "next_ids": [2] }],
                     "layers": [
                       {
                         "id": 2,
                         "type": "activation",
                         "options": { "activation": "relu" },
                         "next_ids": [3]
                       },
                       {
                         "id": 3,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "valid",
                           "activation": "relu"
                         },
                         "next_ids": [4]
                       },
                       {
                         "id": 4,
                         "type": "max_pooling_2d",
                         "options": { "pool_size": [2, 2], "strides": [2, 2], "padding": "valid" },
                         "next_ids": [5]
                       },
                       { "id": 5, "type": "flatten", "options": {}, "next_ids": [6] },
                       {
                         "id": 6,
                         "type": "dense",
                         "options": { "units": 10, "activation": "relu" },
                         "next_ids": []
                       }
                     ],
                     "compile": {
                       "optimizer": { "type": "adam", "learning_rate": 0.001 },
                       "loss": "sparse_categorical_crossentropy",
                       "metrics": ["accuracy"]
                     },
                     "fit": { "epochs": 10, "batch_size": 128 }
                   }
                   """, ModelConfig.class);
            String pythonCode =
            """
            from keras.datasets import cifar10
            from keras.models import Model
            from keras.optimizers import Adam
            from keras import layers
            (train_data, train_label), (test_data , test_label) = cifar10.load_data()
            
            input_layer = layers.Input(shape=(32,32,3))
            layer2 = layers.Activation(activation="relu")(input_layer)
            layer3 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , activation="relu")(layer2)
            layer4 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid")(layer3)
            layer5 = layers.Flatten()(layer4)
            output_layer = layers.Dense(units=10 , activation="relu")(layer5)
            optimizer = Adam(learning_rate=0.001000)
            model = Model(inputs = input_layer , outputs = output_layer)
            model.compile(
                optimizer=optimizer,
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
