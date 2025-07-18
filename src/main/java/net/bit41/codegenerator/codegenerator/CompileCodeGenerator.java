package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;

import java.util.List;

public class CompileCodeGenerator extends CodeGenerator {

    private final String optimizer;
    private final String loss;
    private final List<String> metrics;

    //----------------------------------------
    public CompileCodeGenerator(String optimizer, String loss, List<String> metrics) {
        super.code = new BlockCode();
        this.optimizer = optimizer;
        this.loss = loss;
        this.metrics = metrics;
        createCompileCode();
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createCompileCode() {
        super.code.importCode = """
                from keras.models import Model
                """;
        StringBuilder metrics = new StringBuilder();
        for (var met : this.metrics) {
            metrics.append(met);
        }
        super.code.workCode = String.format("""
                
                model = Model(inputs = input_layer , outputs = output_layer)
                model.compile(
                    optimizer="%s",
                    loss="%s",
                    metrics=["%s"]
                )
                """, optimizer, loss, metrics);
    }
}
