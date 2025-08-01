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
                     "inputs": [
                       {
                         "id": 1,
                         "type": "fashion_mnist",
                         "options": {},
                         "next_ids": [2]
                       }
                     ],
                     "layers": [
                       {
                         "id": 2,
                         "type": "reshape",
                         "options": {
                           "target_shape": [28, 28, 1]
                         },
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
                         "next_ids": [6]
                       },
                       {
                         "id": 6,
                         "type": "max_pooling_2d",
                         "options": {
                           "pool_size": [2, 2],
                           "strides": [2, 2],
                           "padding": "valid",
                           "data_format": "channels_last"
                         },
                         "next_ids": [7]
                       },
                       {
                         "id": 7,
                         "type": "flatten",
                         "options": {},
                         "next_ids": [8]
                       },
                       {
                         "id": 8,
                         "type": "dense",
                         "options": {
                           "units": 128,
                           "activation": "relu"
                         },
                         "next_ids": [9]
                       },
                       {
                         "id": 9,
                         "type": "dropout",
                         "options": {
                           "rate": 0.4,
                           "seed": 0
                         },
                         "next_ids": [10]
                       },
                       {
                         "id": 10,
                         "type": "dense",
                         "options": {
                           "units": 10,
                           "activation": "softmax"
                         },
                         "next_ids": []
                       }
                     ],
                     "compile": {
                       "optimizer": "adam",
                       "loss": "sparse_categorical_crossentropy",
                       "metrics": ["accuracy"]
                     },
                     "fit": {
                       "epochs": 10,
                       "batch_size": 128
                     }
                   }
                   """, ModelConfig.class);
            String pythonCode =
            """
            from keras.datasets import fashion_mnist
            from keras.models import Model
            from keras import layers
            (train_data, train_label), (test_data , test_label) = fashion_mnist.load_data()
            
            train_data = train_data.reshape(60000,28*28).astype("float32")
            test_data = test_data.reshape(10000,28*28).astype("float32")
            
            input_layer = layers.Input(shape=(784,))
            layer2 = layers.Reshape(target_shape=(28,28))(input_layer)
            layer3 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(layer2)
            layer4 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer4)
            layer5 = layers.Conv2D(filters=32 , kernel_size=(3,3) , strides=(1,1) , padding="valid" , data_format="channels_last" , dilation_rate=(1,1) , groups=1 , activation="relu")(layer5)
            layer6 = layers.MaxPooling2D(pool_size=(2,2) , strides=(2,2) , padding="valid" , data_format="channels_last")(layer6)
            layer7 = layers.Flatten()(layer7)
            layer8 = layers.Dense(units=128 , activation="relu")(layer8)
            layer9 = layers.Dropout(rate=0.400000 , seed=0)(layer9)
            output_layer = layers.Dense(units=10 , activation="softmax")(layer10)
            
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
