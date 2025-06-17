package net.bit41.codemaker;

public class Main {

    public static void main(String[] args) {
        CodeManager instance = new CodeManager();
        instance.createCodeData("""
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
		                    "type": "conv2D",
		                    "options": {
		                        "filters": 32,
		                        "kernel_size": [
		                            3,
		                            3
		                        ],
		                        "activation": "relu"
		                    }
		                },
		                {
		                    "id": 2,
		                    "type": "maxPooling2D",
		                    "options": {
		                        "pool_size": [
		                            2,
		                            2
		                        ]
		                    }
		                },
		                {
		                    "id": 3,
		                    "type": "flatten",
		                    "options": {}
		                },
		                {
		                    "id": 4,
		                    "type": "dense",
		                    "options": {
		                        "units": 10,
		                        "activation": "softmax"
		                    }
		                }
		            ],
		            "compile": {
		                "optimizer": "adam",
		                "loss": "sparse_categorical_crossentropy",
		                "metrics": [
		                    "accuracy"
		                ]
		            }
		        }""", CodeLang.Keras);

        ModelCode modelCode = instance.getModelCode();
        System.out.println(modelCode.getCode());
    }
}
