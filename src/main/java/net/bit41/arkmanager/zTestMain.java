package net.bit41.arkmanager;

import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.codegenerator.ModelCode;

public class zTestMain {
    public static void main(String[] args) {
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            ModelConfig modelConfig = objectMapper.readValue("""
                    {
                      "version": 1,
                      "inputs": [
                        {
                          "id": 1,
                          "type": "cifar10",
                          "next_ids": [
                            2
                          ]
                        }
                      ],
                      "layers": [
                        {
                          "id": 2,
                          "type": "conv_2d",
                          "options": {
                            "filters": 32,
                            "kernel_size": [
                              3,
                              3
                            ],
                            "activation": "relu"
                          },
                          "next_ids": [
                            3
                          ]
                        },
                        {
                          "id": 3,
                          "type": "max_pooling_2d",
                          "options": {
                            "pool_size": [
                              2,
                              2
                            ]
                          },
                          "next_ids": [
                            4
                          ]
                        },
                        {
                          "id": 4,
                          "type": "flatten",
                          "options": {},
                          "next_ids": [
                            5
                          ]
                        },
                        {
                          "id": 5,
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
                        "metrics": [
                          "accuracy"
                        ]
                      },
                      "fit": {
                        "epochs": 10,
                        "batch_size": 128
                      }
                    }
                    
                    """ , ModelConfig.class);

            ArkManager arkManager = new ArkManager();
            System.out.println("Client Code");
            ModelCode modelCodeClient = arkManager.getClientModelCode(modelConfig);
            System.out.println(modelCodeClient.getCode());
            System.out.println("=============================================");
            System.out.println("=============================================");
            System.out.println("=============================================");
            System.out.println("Train Code");
            ModelCode modelCodeTrain = arkManager.getTrainModelCode(modelConfig);
            System.out.println(modelCodeTrain.getCode());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
