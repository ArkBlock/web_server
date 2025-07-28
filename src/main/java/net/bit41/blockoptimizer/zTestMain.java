package net.bit41.blockoptimizer;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.CodeLang;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.ModelConfig;

import java.util.List;

public class zTestMain {
	public static void main(String[] args){
		try{
			ObjectMapper objectMapper = new ObjectMapper();
			ModelConfig modelConfig = objectMapper.readValue("""
					{
					    "version": 1,
					    "inputs": [
					        {
					            "id": 1,
					            "type": "cifar10",
					            "options": {},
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
					                "strides": [
					                    1,
					                    1
					                ],
					                "padding": "valid",
					                "data_format": "channels_last",
					                "dilation_rate": [
					                    1,
					                    1
					                ],
					                "groups": 1,
					                "activation": "relu",
					                "use_bias": false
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
					                    3,
					                    3
					                ],
					                "strides": [
					                    1,
					                    1
					                ],
					                "padding": "valid",
					                "data_format": "channels_last",
					                "dilation_rate": [
					                    1,
					                    1
					                ],
					                "groups": 1,
					                "activation": "relu",
					                "use_bias": false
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
					                ],
					                "strides": [
					                    2,
					                    2
					                ],
					                "padding": "valid",
					                "data_format": "channels_last"
					            },
					            "next_ids": [
					                5
					            ]
					        },
					        {
					            "id": 5,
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
					                "data_format": "channels_last",
					                "dilation_rate": [
					                    1,
					                    1
					                ],
					                "groups": 1,
					                "activation": "relu",
					                "use_bias": false
					            },
					            "next_ids": [
					                6
					            ]
					        },
					        {
					            "id": 6,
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
					                "data_format": "channels_last",
					                "dilation_rate": [
					                    1,
					                    1
					                ],
					                "groups": 1,
					                "activation": "relu",
					                "use_bias": false
					            },
					            "next_ids": [
					                7
					            ]
					        },
					        {
					            "id": 7,
					            "type": "max_pooling_2d",
					            "options": {
					                "pool_size": [
					                    2,
					                    2
					                ],
					                "strides": [
					                    2,
					                    2
					                ],
					                "padding": "valid",
					                "data_format": "channels_last"
					            },
					            "next_ids": [
					                8
					            ]
					        },
					        {
					            "id": 8,
					            "type": "flatten",
					            "options": {},
					            "next_ids": [
					                9
					            ]
					        },
					        {
					            "id": 9,
					            "type": "dense",
					            "options": {
					                "units": 10,
					                "activation": "relu"
					            },
					            "next_ids": [
					                10
					            ]
					        },
					        {
					            "id": 10,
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
			BlockCode preprocessing = new BlockCode(
					"from keras.datasets import cifar10",
					"""
							(train_data, train_label), (test_data , test_label) = cifar10.load_data()
				
							input_layer = layers.Input(shape=(32,32,3))
							"""
					);
			OptmManager optmrManager = new OptmManager(modelConfig , CodeLang.Keras);
			List<BlockCode> blockCodeList = optmrManager.createCodes(preprocessing);
			System.out.println(blockCodeList);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
