package net.bit41.blockoptimizer;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.codegenerator.ModelCodeGenerator;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            ModelConfig modelConfig = mapper.readValue("""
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
                            3,4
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
                    
                    """, ModelConfig.class);
            ModelOptimizerGenerator optimizerCode = new ModelOptimizerGenerator(modelConfig);;
            boolean isShowClient = false;
            List<String> codes;

            if(!isShowClient) {
                // ture = Show clientCode, false = Show ServerCode
                codes = optimizerCode.createOptimizerCode(isShowClient);
            }
            else {
                codes = optimizerCode.createOptimizerCode(isShowClient);
            }
            for(var code : codes){
                System.out.print(code);
            }
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
