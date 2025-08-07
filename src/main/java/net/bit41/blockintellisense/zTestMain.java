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
                     "inputs": [{ "id": 1, "type": "mnist", "options": {}, "next_ids": [2] }],
                     "layers": [
                       {
                         "id": 2,
                         "type": "reshape",
                         "options": { "target_shape": [1, 784] },
                         "next_ids": [3]
                       },
                       {
                         "id": 3,
                         "type": "simple_rnn",
                         "options": { "units": 50, "activation": "tanh", "use_bias": true },
                         "next_ids": [4]
                       },
                       {
                         "id": 4,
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
            from keras.datasets import mnist
            from keras.models import Model
            from keras.optimizers import Adam
            from keras import layers
            (train_data, train_label), (test_data , test_label) = mnist.load_data()
            
            input_layer = layers.Input(shape=(28,28,1))
            layer2 = layers.Reshape(target_shape=(1,784))(input_layer)
            layer3 = layers.SimpleRNN(units=50 , activation="tanh" , use_bias=True)(layer2)
            output_layer = layers.Dense(units=10 , activation="relu")(layer3)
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
