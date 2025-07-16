package net.bit41.codegenerator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.*;
import net.bit41.blockdata.modeldto.*;

import java.util.List;

public class zTestMain {

    public static void main(String[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            ModelConfig modelConfig = mapper.readValue("""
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
                    """, ModelConfig.class);
            ModelCodeGenerator mcg = new ModelCodeGenerator(modelConfig);
            boolean isShowClient = false;
            List<String> codes;
            if(!isShowClient) {
                // ture = Show clientCode, false = Show ServerCode
                codes = mcg.createCodes(isShowClient);
            }
            else {
                codes = mcg.createCodes(isShowClient);
            }
            for(var code : codes){
                System.out.print(code);
            }
        }
        catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
