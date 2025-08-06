package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.CompileOptimizer;

import java.util.List;

public class CompileCodeGenerator extends CodeGenerator {

    private final CompileOptimizer optimizer;
    private final String loss;
    private final List<String> metrics;

    //----------------------------------------
    public CompileCodeGenerator(CompileOptimizer optimizer, String loss, List<String> metrics) {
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
                from keras.optimizers import Adam
                """;
        StringBuilder metrics = new StringBuilder();
        for (var met : this.metrics) {
            metrics.append(met);
        }
        super.code.workCode = String.format("""
                optimizer = Adam(learning_rate=%f)
                model = Model(inputs = input_layer , outputs = output_layer)
                model.compile(
                    optimizer=optimizer,
                    loss="%s",
                    metrics=["%s"]
                )
                """,optimizer.learning_rate, loss, metrics);
    }
}
