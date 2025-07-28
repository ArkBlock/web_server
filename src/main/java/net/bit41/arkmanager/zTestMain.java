package net.bit41.arkmanager;

import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.modeldto.ModelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockintellisense.ModelErrors;
import net.bit41.blockdata.modelcode.ModelCode;

public class zTestMain {
    public static void main(String[] args) {
        String json = """
                {
                      "version": 1,
                      "inputs": [
                         {
                            "id": 1,
                            "type": "mnist",
                            "next_ids": [
                               111
                            ]
                         }
                      ],
                      "layers": [
                         {
                            "id": 111,
                            "type": "flatten",
                            "options": {},
                            "next_ids": [
                               222
                            ]
                         },
                         {
                            "id": 222,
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
                         "epochs": 5,
                         "batch_size": 128
                      }
                   }
                """;


        try{
            ObjectMapper objectMapper = new ObjectMapper();
            ModelConfig modelConfig = objectMapper.readValue(json, ModelConfig.class);

            ArkManager arkManager = new ArkManager();
//            System.out.println("Client Code");
//            ModelCode modelCodeClient = arkManager.getClientModelCode(modelConfig , CodeLang.Keras);
//            System.out.println(modelCodeClient.getCode());

            System.out.println("Train Code");
            ModelCode modelCodeTrain = arkManager.getOptimizerCode(modelConfig , CodeLang.Keras);
            System.out.println(modelCodeTrain.getCode());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}