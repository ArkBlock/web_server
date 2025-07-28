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
        "type": "mnist",
        "next_ids": [111]
      }
    ],
    "layers": [
      {
        "id": 111,
        "type": "flatten",
        "options": {},
        "next_ids": [222]
      },
      {
        "id": 222,
        "type": "dense",
        "options": {
          "units": 32,
          "activation": "relu"
        },
        "next_ids": []
      }
    ],
    "compile": {
      "optimizer": "adam",
      "loss": "sparse_categorical_crossentropy",
      "metrics": [
        "accuracy"
      ]
    },
    "fit": {
      "epochs": 5,
      "batch_size": 128
    }
  }
                    """, ModelConfig.class);
            String pythonCode =
                    """
from keras.datasets import mnist
from keras.models import Model
from keras import layers
(train_data, train_label), (test_data , test_label) = mnist.load_data()

train_data = train_data.reshape(60000,28*28).astype("float32")
test_data = test_data.reshape(10000,28*28).astype("float32")

input_layer = layers.Input(shape=(784,))
layer111 = layers.Flatten()(input_layer)
output_layer = layers.Dense(units=32 , activation="relu")(layer111)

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
