package net.bit41.codegenerator;

import com.fasterxml.jackson.core.JsonProcessingException;
import net.bit41.codegenerator.modelcodegenerator.CodeLang;
import net.bit41.codegenerator.modelcodegenerator.ModelCode;
import net.bit41.codegenerator.modelcodegenerator.ModelCodeGenerator;

public class TestMain {

    public static void main(String[] args) {
        try {
	        ModelCodeGenerator instance = new ModelCodeGenerator();
	        ModelCode modelCode = instance.modelCodeGenerator("""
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
        "filters": 32,
        "kernel_size": [
          3,
          3
        ],
        "strides": [
          1,
          1
        ],
        "padding": "valid",
        "activation": "relu",
        "use_bias": true,
        "input_shape": [
          28,
          28,
          1
        ]
      }
    },
    {
      "id": 2,
      "type": "flatten",
      "options": {}
    },
    {
      "id": -1,
      "type": "flatten",
      "options": {}
    },
    {
      "id": 3,
      "type": "dense",
      "options": {
        "units": 10,
        "activation": "softmax",
        "use_bias": true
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
""", CodeLang.Keras);
	        System.out.println(modelCode.getCode());
        } catch (RuntimeException | JsonProcessingException e) {
	        throw new RuntimeException(e);
        }
    }
}
