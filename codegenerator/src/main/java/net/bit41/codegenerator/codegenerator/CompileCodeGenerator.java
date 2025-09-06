package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.blockdata.modeldto.CompileConfig;
import net.bit41.blockdata.modeldto.CompileOptimizer;

import java.util.List;

public class CompileCodeGenerator extends CodeGenerator {

    CompileConfig compileConfig;

    //----------------------------------------
    public CompileCodeGenerator(CompileConfig compileConfig) {
        super.code = new BlockCode();
        this.compileConfig = compileConfig;
        createCompileCode();
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createCompileCode() {
        String optimizerName = compileConfig.optimizer.type.name();
        optimizerName = optimizerName.substring(0,1).toUpperCase() + optimizerName.substring(1,optimizerName.length());
        super.code.importCode = String.format("""
                from keras.models import Model
                from keras.optimizers import %s
                """, optimizerName);
        StringBuilder metrics = new StringBuilder();
        for (var met : this.compileConfig.metrics) {
            metrics.append(met);
        }
        super.code.workCode = String.format("""
                
                optimizer = %s(learning_rate=%f)
                model = Model(inputs = input_layer , outputs = output_layer)
                model.compile(
                    optimizer=optimizer,
                    loss="%s",
                    metrics=["%s"]
                )
                """,optimizerName, compileConfig.optimizer.learning_rate, compileConfig.loss, metrics);
    }
}
