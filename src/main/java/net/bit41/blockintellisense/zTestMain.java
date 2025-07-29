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
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "valid",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "groups": 1,
                           "activation": "relu"
                         },
                         "next_ids": [3]
                       },
                       {
                         "id": 3,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [2, 2],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [4]
                       },
                       {
                         "id": 4,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [4, 4],
                           "strides": [2, 2],
                           "padding": "same",
                           "data_format": "channels_last"
                         },
                         "next_ids": [5]
                       },
                       {
                         "id": 5,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [4, 4],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [6]
                       },
                       { "id": 6, "type": "flatten", "options": {}, "next_ids": [7] },
                       {
                         "id": 7,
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
                     "fit": { "epochs": 5, "batch_size": 128 }
                   }
                   """, ModelConfig.class);
            String pythonCode =
            """
            from keras.datasets import cifar10
            from keras.models import Model
            from keras import layers
            (train_data, train_label), (test_data , test_label) = cifar10.load_data()
            
            input_layer = layers.Input(shape=(32,32,3))
            layer2 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(input_layer)
            layer3 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer2)
            layer4 = layers.MaxPooling2D(pool_size=(4,4) , strides=(2,2) , padding="same" , data_format="channels_last")(layer3)
            layer5 = layers.MaxPooling2D(pool_size=(4,4) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer4)
            layer6 = layers.Flatten()(layer5)
            output_layer = layers.Dense(units=10 , activation="relu")(layer6)
            
            model = Model(inputs = input_layer , outputs = output_layer)
            model.compile(
                optimizer="adam",
                loss="sparse_categorical_crossentropy",
                metrics=["accuracy"]
            )
            model.fit(train_data ,train_label ,epochs=5 , batch_size=128, validation_split=0.2)
            
            """;
            ErrorManager em = new ErrorManager(modelConfig, pythonCode);
            ModelErrors msg = em.errorCheck();
            System.out.println(msg);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
