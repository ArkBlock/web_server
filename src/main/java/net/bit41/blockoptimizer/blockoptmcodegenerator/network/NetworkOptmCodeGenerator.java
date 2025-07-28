package net.bit41.blockoptimizer.blockoptmcodegenerator.network;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.ModelConfig;
import net.bit41.blockoptimizer.blockoptmcodegenerator.OptmCodeGenerator;

public class NetworkOptmCodeGenerator extends OptmCodeGenerator {

	ModelConfig modelConfig;
	public NetworkOptmCodeGenerator(ModelConfig modelConfig){
		super.code = new BlockCode();
		this.modelConfig = modelConfig;

		createCode();
	}

	@Override
	protected void createCode() {
		String model_json = "";
		try{
			model_json = new ObjectMapper().writeValueAsString(modelConfig);
		} catch (Exception e){
			System.out.println(e.getMessage());
		}

		super.code.importCode = """
				from modules.optimizer_api_sender import OptimizerApiSender
				import json
				""";

		super.code.workCode = String.format("""
				model_json = \"""
				%s
				\"""
				model_dict = json.loads(model_json)
				for key, value in study.best_params.items():
				        layer_id_str, option_name = key.split("_", 1)
				        try:
					        layer_id = int(layer_id_str)
				            for layer in model_dict["layers"]:
				                if layer["id"] == layer_id and option_name in layer["options"]:
				                    layer["options"][option_name] = value
				        except:
				            continue;
				model_json = json.dumps(model_dict)
				
				optimizer_api_sender = OptimizerApiSender()
				optimizer_api_sender.send_end(model_json)
				""", model_json);
	}
}
