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
					{"version":1,"inputs":[{"id":1,"type":"mnist","options":{},"next_ids":[2]}],"layers":[{"id":2,"type":"flatten","options":{},"next_ids":[3]},{"id":3,"type":"dense","options":{"units":128,"activation":"relu"},"next_ids":[4]},{"id":4,"type":"dense","options":{"units":10,"activation":"softmax"},"next_ids":[]}],"compile":{"optimizer":{"type":"adam","learning_rate":0.001},"loss":"sparse_categorical_crossentropy","metrics":["accuracy"]},"fit":{"epochs":10,"batch_size":128}}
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
