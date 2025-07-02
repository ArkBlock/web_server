package net.bit41.blockintellisense;

import com.fasterxml.jackson.core.JsonProcessingException;
import net.bit41.blockintellisense.modelerrorv2.ErrorManager;
import net.bit41.blockintellisense.modelerrorv2.ModelErrors;


public class Main {

    public static void main(String[] args) {
	   try {
           ErrorManager em = new ErrorManager();
           ModelErrors msg = em.errorCheck("""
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
                   "activation": "relu"
                   }
                   },
                   {
                   "id": 2,
                   "type": "max_pooling_2d",
                   "options": {
                   "pool_size": [
                     2,
                     2
                   ]
                   }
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
                   },
                   "fit": {
                   "epochs": 10,
                   "batch_size": 128
                   }
                   }
                   """);
           for(var errors : msg.modelErrorList){
			   System.out.println(errors.message);
           }
       }
       catch (JsonProcessingException e) {
		   throw new RuntimeException(e);
	   }
    }
}
