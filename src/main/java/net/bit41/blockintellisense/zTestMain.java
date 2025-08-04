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
                     "inputs": [{ "id": 1, "type": "cifar10", "options": {}, "next_ids": [2, 3] }],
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
                         "next_ids": [4]
                       },
                       {
                         "id": 3,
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
                         "next_ids": [5]
                       },
                       {
                         "id": 4,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [2, 2],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [6]
                       },
                       {
                         "id": 5,
                         "type": "activation",
                         "options": { "activation": "relu" },
                         "next_ids": [7]
                       },
                       {
                         "id": 6,
                         "type": "dropout",
                         "options": { "rate": 0.5, "seed": 0 },
                         "next_ids": [8]
                       },
                       {
                         "id": 7,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [1, 1],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [9]
                       },
                       {
                         "id": 8,
                         "type": "batch_normalization",
                         "options": {
                           "axis": 1,
                           "momentum": 0.99,
                           "epsilon": 0.001,
                           "center": true,
                           "scale": true,
                           "beta_initializer": "zeros",
                           "gamma_initializer": "ones"
                         },
                         "next_ids": [10]
                       },
                       { "id": 9, "type": "flatten", "options": {}, "next_ids": [11] },
                       {
                         "id": 10,
                         "type": "dense",
                         "options": { "units": 10, "activation": "relu" },
                         "next_ids": [13]
                       },
                       {
                         "id": 11,
                         "type": "dense",
                         "options": { "units": 10, "activation": "relu" },
                         "next_ids": [12]
                       },
                       {
                         "id": 12,
                         "type": "dense",
                         "options": { "units": 10, "activation": "relu" },
                         "next_ids": [13]
                       },
                       {
                         "id": 13,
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
            from keras.models import Model
            from keras import layers
            layer2 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(input_layer)
            layer3 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(input_layer)
            layer4 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer2)
            layer5 = layers.Activation(activation="relu")(layer3)
            layer6 = layers.Dropout(rate=0.500000 , seed=0)(layer4)
            layer7 = layers.MaxPooling2D(pool_size=(1,1) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer5)
            layer8 = layers.BatchNormalization(axis=1 , momentum=0.990000 , epsilon=0.001000 , center=True , scale=True , beta_initializer="zeros" , gamma_initializer="ones")(layer6)
            layer9 = layers.Flatten()(layer7)
            layer10 = layers.Dense(units=10 , activation="relu")(layer8)
            layer11 = layers.Dense(units=10 , activation="relu")(layer9)
            layer12 = layers.Dense(units=10 , activation="relu")(layer11)
            layer_add = layers.add([layer10,layer12])
            output_layer = layers.Dense(units=10 , activation="relu")(layer_add)
            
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
