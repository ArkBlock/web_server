package net.bit41.codemaker;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

public class CodeManager {

    private CodeData codeData;

    private BasicCode basicCode;
    private LayersCode layersCode;
    private ComplieCode complieCode;

    private CodeLang codeLang;

    private ModelCode getModelCode(){
        return new ModelCode(
                basicCode.getCode() + "\n" +
                layersCode.getCode() + "\n" +
                complieCode.getCode(),
                codeLang);
    }

    public ModelCode createCodeData(String jsonData , CodeLang codeLang) {
        this.codeLang = codeLang;
        ObjectMapper om = new ObjectMapper();
        try {
            this.codeData = om.readValue(jsonData, CodeData.class);
            createCode();
            return getModelCode();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }
    private void createCode(){
        basicCode = BasicCode.createBasicCode();
        layersCode = LayersCode.createLayersCode(codeData);
        complieCode = ComplieCode.createCompileCode(codeData);
    }
}

class CodeData {
    public int version;
    public List<Input> inputs;
    public List<Layer> layers;
    public CompileConfig compile;
}

class Layer {
    public int id;
    public String type;
    public Map<String, Object> options;
}

class Input {
    public int id;
}

class CompileConfig {
    public String optimizer;
    public String loss;
    public List<String> metrics;
}