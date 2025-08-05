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
                           "kernel_size": [1, 1],
                           "strides": [1, 1],
                           "padding": "valid",
                           "activation": "relu"
                         },
                         "next_ids": [3, 4]
                       },
                       {
                         "id": 3,
                         "type": "separable_conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [5, 5],
                           "strides": [1, 1],
                           "padding": "same",
                           "depth_multiplier": 1,
                           "activation": "relu"
                         },
                         "next_ids": [5]
                       },
                       {
                         "id": 4,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [5, 5],
                           "strides": [1, 1],
                           "padding": "same",
                           "activation": "relu"
                         },
                         "next_ids": [6]
                       },
                       {
                         "id": 5,
                         "type": "average_pooling_2d",
                         "options": { "pool_size": [2, 2], "strides": [2, 2], "padding": "valid" },
                         "next_ids": [7]
                       },
                       {
                         "id": 6,
                         "type": "max_pooling_2d",
                         "options": { "pool_size": [2, 2], "strides": [2, 2], "padding": "valid" },
                         "next_ids": [8]
                       },
                       {
                         "id": 7,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "activation": "relu"
                         },
                         "next_ids": [9]
                       },
                       {
                         "id": 8,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "activation": "relu"
                         },
                         "next_ids": [10]
                       },
                       {
                         "id": 9,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "activation": "relu"
                         },
                         "next_ids": [11]
                       },
                       {
                         "id": 10,
                         "type": "conv_2d",
                         "options": {
                           "filters": 32,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "activation": "relu"
                         },
                         "next_ids": [12]
                       },
                       {
                         "id": 11,
                         "type": "average_pooling_2d",
                         "options": { "pool_size": [2, 2], "strides": [2, 2], "padding": "valid" },
                         "next_ids": [13]
                       },
                       {
                         "id": 12,
                         "type": "max_pooling_2d",
                         "options": { "pool_size": [2, 2], "strides": [2, 2], "padding": "valid" },
                         "next_ids": [13]
                       },
                       {
                         "id": 13,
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
            layer2 = layers.Conv2D(filters=32 , kernel_size=(1,1) , strides=(1,1) , padding="valid" , activation="relu")(input_layer)
            layer3 = layers.SeparableConv2D(filters=32 , kernel_size=(5,5) , strides=(1,1) , padding="same" , depth_multiplier=1 , activation="relu")(layer2)
            layer4 = layers.Conv2D(filters=32 , kernel_size=(5,5) , strides=(1,1) , padding="same" , activation="relu")(layer2)
            layer5 = layers.AveragePooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid")(layer3)
            layer6 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid")(layer4)
            layer7 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="same" , activation="relu")(layer5)
            layer8 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="same" , activation="relu")(layer6)
            layer9 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="same" , activation="relu")(layer7)
            layer10 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="same" , activation="relu")(layer8)
            layer11 = layers.AveragePooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid")(layer9)
            layer12 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid")(layer10)
            layer_add = layers.add([layer11,layer12])
            output_layer = layers.BatchNormalization(axis=1 , momentum=0.990000 , epsilon=0.001000 , center=True , scale=True , beta_initializer="zeros" , gamma_initializer="ones")(layer_add)
            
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
