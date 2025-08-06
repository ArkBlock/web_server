package BACKPUP;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.CompileOptimizer;

import java.util.List;

public class CompileOptimizerGenerator extends CodeOptimizerGenerator {
    private final List<String> metrics;

    //----------------------------------------
    public CompileOptimizerGenerator(List<String> metrics, CompileOptimizer OptimizerType) {
        super.code = new BlockCode();
        this.metrics = metrics;
        createCompileCode(OptimizerType);
    }

    //----------------------------------------

    //----------------------------------------
    private void createCompileCode(CompileOptimizer OptimizerType) {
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
                """, OptimizerType.type, metrics);


    }

    @Override
    public BlockCode getCode() {
        return null;
    }
}
