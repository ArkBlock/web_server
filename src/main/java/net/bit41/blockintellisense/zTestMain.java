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
                          "type": "dense",
                          "options": { "units": 10, "activation": "relu" },
                          "next_ids": [3]
                        },
                        {
                          "id": 3,
                          "type": "dense",
                          "options": { "units": 10, "activation": "relu" },
                          "next_ids": [4]
                        },
                        {
                          "id": 4,
                          "type": "dense",
                          "options": { "units": 10, "activation": "relu" },
                          "next_ids": [5]
                        },
                        {
                          "id": 5,
                          "type": "dense",
                          "options": { "units": 10, "activation": "relu" },
                          "next_ids": [6]
                        },
                        {
                          "id": 6,
                          "type": "dense",
                          "options": { "units": 10, "activation": "relu" },
                          "next_ids": [7]
                        },
                        {
                          "id": 7,
                          "type": "conv_2d",
                          "options": {
                            "filters": 32,
                            "data_format": "channels_last",
                            "dilation_rate": "1,1",
                            "groups": 1,
                            "activation": "relu",
                            "use_bias": true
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
            String pyhtonCode = """
                    layer1 = layers.Dense(units=128, activate='relu')(input_layer)
                    layer2 = layers.Dense(units=56, activate='relu')(layer1)
                    layer3 = layers.Dense(units=10, activate='relu')(layer2)
                    """;
            ErrorManager em = new ErrorManager(modelConfig, pyhtonCode);
            ModelErrors msg = em.errorCheck();
            System.out.println(msg);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
