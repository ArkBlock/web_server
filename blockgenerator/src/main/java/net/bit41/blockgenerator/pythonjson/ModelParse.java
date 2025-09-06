package net.bit41.blockgenerator.pythonjson;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.bit41.blockgenerator.modeldto.*;

import java.util.ArrayList;
import java.util.List;

public class ModelParse {
    public void ConverterMake(String PythonData) {
        try {
            String[] Data = PythonData.split("\n");  // PythonCode를 개행을 기준으로 나눠, 한줄 씩 확인하게 함
            List<LayerConfig> layers = new ArrayList<>();
            CompileConfig compile = new CompileConfig();
            TrainConfig fit = new TrainConfig();
            List<InputConfig> inputs = List.of(new InputConfig());
            String line;

            int layerId = 0;
            for (int i = 4; i < Data.length; i++) {
                line = Data[i].trim().replace(" ", "");  // PythonCode의 공백을 없애줌

                if (Data[i].contains("layers.") && !Data[i].startsWith("input_layer")) {
                    layers.add(LayerParse.parseLayer(line, ++layerId));
                }
                if (Data[i].contains(".compile")) {
                    compile = CompileParse.parseCompile(line);
                }
                if (Data[i].contains(".fit")) {
                    fit = TrainParse.parseFit(line);
                }
            }

            ModelConfig model = new ModelConfig();
            model.version = 1;
            model.inputs = inputs;
            model.layers = layers;
            model.compile = compile;
            model.fit = fit;

            // Json 형식으로 출력
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(model);
            System.out.println(json);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
