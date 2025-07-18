package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.codegenerator.codegenerator.CodeGenerator;

import java.util.List;

public class CompileOptimizerGenerator extends CodeGenerator {
    private final List<String> metrics;

    //----------------------------------------
    public CompileOptimizerGenerator(List<String> metrics, String OptimizerType) {
        super.code = new BlockCode();
        this.metrics = metrics;
        createCompileCode(OptimizerType);
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createCompileCode(String OptimizerType) {
        super.code.importCode = """
                import keras
                from keras import Model
                """;
        StringBuilder metrics = new StringBuilder();
        for (var met : this.metrics) {
            metrics.append(met);
        }
        super.code.workCode = String.format("""
                    model = Model(inputs = input_layer, outputs = output_layer)
                
                    model.compile(optimizer=keras.optimizers.%s(learning_rate=learning_rate),
                                loss= loss_function,
                                metrics=['%s'])
                
                    return model
                """, OptimizerType, metrics);


    }
}
