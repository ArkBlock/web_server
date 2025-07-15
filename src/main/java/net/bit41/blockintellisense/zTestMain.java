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
            "id": 1
        }
    ],
    "layers": [
        {
            "id": 1,
            "type": "conv_2d",
            "options": {
                "filter": 32,
                "kernel_size": [
                    3,
                    3
                ],
                "activation": "relu"
            }
        },
        {
            "id": 2,
            "type": "max_pooling_2d",
            "options": {
                "pool_size": [
                    100,
                    100
                ]
            }
        },
        {
            "id": 3,
            "type": "dense",
            "options": {
                "units": 128,
                "activation": "relu"
            }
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
        "epochs": 10,
        "batch_size": 128
    }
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
       }
       catch (JsonProcessingException e) {
		   throw new RuntimeException(e);
	   }
    }
}
