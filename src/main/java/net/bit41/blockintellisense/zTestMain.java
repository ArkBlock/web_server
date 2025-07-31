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
                           "filters": 64,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "groups": 1,
                           "activation": "relu"
                         },
                         "next_ids": [3]
                       },
                       {
                         "id": 3,
                         "type": "conv_2d",
                         "options": {
                           "filters": 64,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "groups": 1,
                           "activation": "relu"
                         },
                         "next_ids": [4]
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
                         "next_ids": [5]
                       },
                       {
                         "id": 5,
                         "type": "dropout",
                         "options": { "rate": 0.25, "seed": 0 },
                         "next_ids": [6]
                       },
                       {
                         "id": 6,
                         "type": "separable_conv_2d",
                         "options": {
                           "filters": 128,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "depth_multiplier": 1,
                           "activation": "relu"
                         },
                         "next_ids": [7]
                       },
                       {
                         "id": 7,
                         "type": "separable_conv_2d",
                         "options": {
                           "filters": 128,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "depth_multiplier": 1,
                           "activation": "relu"
                         },
                         "next_ids": [8]
                       },
                       {
                         "id": 8,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [2, 2],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [9]
                       },
                       {
                         "id": 9,
                         "type": "dropout",
                         "options": { "rate": 0.3, "seed": 0 },
                         "next_ids": [10]
                       },
                       {
                         "id": 10,
                         "type": "depthwise_conv_2d",
                         "options": {
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "depth_multiplier": 1,
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "activation": "relu"
                         },
                         "next_ids": [11]
                       },
                       {
                         "id": 11,
                         "type": "conv_2d",
                         "options": {
                           "filters": 256,
                           "kernel_size": [3, 3],
                           "strides": [1, 1],
                           "padding": "same",
                           "data_format": "channels_last",
                           "dilation_rate": [1, 1],
                           "groups": 1,
                           "activation": "relu"
                         },
                         "next_ids": [12]
                       },
                       {
                         "id": 12,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [2, 2],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [13]
                       },
                       {
                         "id": 13,
                         "type": "dropout",
                         "options": { "rate": 0.4, "seed": 0 },
                         "next_ids": [14]
                       },
                       { "id": 14, "type": "flatten", "options": {}, "next_ids": [15] },
                       {
                         "id": 15,
                         "type": "dense",
                         "options": { "units": 512, "activation": "relu" },
                         "next_ids": [16]
                       },
                       {
                         "id": 16,
                         "type": "dropout",
                         "options": { "rate": 0.5, "seed": 0 },
                         "next_ids": [17]
                       },
                       {
                         "id": 17,
                         "type": "dense",
                         "options": { "units": 10, "activation": "softmax" },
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
            layer2 = layers.Conv2D(filters=64 , kernel_size=(3,3) , strides=(1,1) , padding="same" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(input_layer)
            layer3 = layers.Conv2D(filters=64 , kernel_size=(3,3) , strides=(1,1) , padding="same" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(layer2)
            layer4 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer3)
            layer5 = layers.Dropout(rate=0.250000 , seed=0)(layer4)
            layer6 = layers.SeparableConv2D(filters=128 , kernel_size=(3,3) , strides=(1,1) , padding="same" , data_format="channels_last" , dilation_rate=(1,1) , depth_multiplier=1 , activation="relu")(layer5)
            layer7 = layers.SeparableConv2D(filters=128 , kernel_size=(3,3) , strides=(1,1) , padding="same" , data_format="channels_last" , dilation_rate=(1,1) , depth_multiplier=1 , activation="relu")(layer6)
            layer8 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer7)
            layer9 = layers.Dropout(rate=0.300000 , seed=0)(layer8)
            layer10 = layers.DepthwiseConv2D(kernel_size=(3,3) , strides=(1,1) , padding="same" , depth_multiplier=1 , data_format="channels_last" , dilation_rate=(1,1) , activation="relu")(layer9)
            layer11 = layers.Conv2D(filters=256 , kernel_size=(3,3) , strides=(1,1) , padding="same" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(layer10)
            layer12 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer11)
            layer13 = layers.Dropout(rate=0.400000 , seed=0)(layer12)
            layer14 = layers.Flatten()(layer13)
            layer15 = layers.Dense(units=512 , activation="relu")(layer14)
            layer16 = layers.Dropout(rate=0.500000 , seed=0)(layer15)
            output_layer = layers.Dense(units=10 , activation="softmax")(layer16)
            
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
