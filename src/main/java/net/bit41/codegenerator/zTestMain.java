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
                    1,
                    1
                ],
                "activation": "relu"
            },
            "next_ids": [
                3
            ]
        },
        {
            "id": 3,
            "type": "conv_2d",
            "options": {
                "filters": 32,
                "kernel_size": [
                    1,
                    1
                ],
                "activation": "relu"
            },
            "next_ids": [
                4
            ]
        },
        {
            "id": 4,
            "type": "max_pooling_2d",
            "options": {
                "pool_size": [
                    2,
                    2
                ]
            },
            "next_ids": [
                5,
                7
            ]
        },
        {
            "id": 5,
            "type": "conv_2d",
            "options": {
                "filters": 64,
                "kernel_size": [
                    1,
                    1
                ],
                "activation": "relu"
            },
            "next_ids": [
                6
            ]
        },
        {
            "id": 6,
            "type": "conv_2d",
            "options": {
                "filters": 64,
                "kernel_size": [
                    1,
                    1
                ],
                "activation": "relu"
            },
            "next_ids": [
                7
            ]
        },
        {
            "id": 7,
            "type": "conv_2d",
            "options": {
                "filters": 64,
                "kernel_size": [
                    3,
                    3
                ],
                "activation": "relu"
            },
            "next_ids": [
                8
            ]
        },
        {
            "id": 8,
            "type": "max_pooling_2d",
            "options": {
                "pool_size": [
                    2,
                    2
                ]
            },
            "next_ids": [
                9
            ]
        },
        {
            "id": 9,
            "type": "flatten",
            "options": {},
            "next_ids": [
                10
            ]
        },
        {
            "id": 10,
            "type": "dense",
            "options": {
                "units": 1024,
                "activation": "relu"
            },
            "next_ids": [
                11
            ]
        },
        {
            "id": 11,
            "type": "dense",
            "options": {
                "units": 512,
                "activation": "relu"
            },
            "next_ids": [
                12
            ]
        },
        {
            "id": 12,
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
