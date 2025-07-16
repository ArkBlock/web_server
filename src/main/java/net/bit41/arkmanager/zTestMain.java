package net.bit41.arkmanager;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockintellisense.ModelErrors;
import net.bit41.blockdata.modelcode.ModelCode;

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
                                "type": "mnist",
                                "next_ids": [
                                    2,
                                    3
                                ]
                            }
                        ],
                        "layers": [
                            {
                                "id": 2,
                                "type": "dense",
                                "options": {
                                    "units": 10,
                                    "activation": "relu"
                                },
                                "next_ids": [
                                    4
                                ]
                            },
                            {
                                "id": 3,
                                "type": "dense",
                                "options": {
                                    "units": 10,
                                    "activation": "relu"
                                },
                                "next_ids": [
                                    5
                                ]
                            },
                            {
                                "id": 4,
                                "type": "dense",
                                "options": {
                                    "units": 10,
                                    "activation": "relu"
                                },
                                "next_ids": [
                                    6
                                ]
                            },
                            {
                                "id": 5,
                                "type": "dense",
                                "options": {
                                    "units": 10,
                                    "activation": "relu"
                                },
                                "next_ids": [
                                    6
                                ]
                            },
                            {
                                "id": 6,
                                "type": "dense",
                                "options": {
                                    "units": 10,
                                    "activation": "relu"
                                },
                                "next_ids": [
                                    7
                                ]
                            },
                            {
                                "id": 7,
                                "type": "dense",
                                "options": {
                                    "units": 10,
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
                            "epochs": 10,
                            "batch_size": 128
                        }
                    }
                    """ , ModelConfig.class);

            ArkManager arkManager = new ArkManager();
//            System.out.println("Client Code");
//            ModelCode modelCodeClient = arkManager.getClientModelCode(modelConfig , CodeLang.Keras);
//            System.out.println(modelCodeClient.getCode());

            System.out.println("Train Code");
            ModelCode modelCodeTrain = arkManager.getTrainModelCode(modelConfig , CodeLang.Keras);
            System.out.println(modelCodeTrain.getCode());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}