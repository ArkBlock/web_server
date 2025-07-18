package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.codegenerator.codegenerator.CodeGenerator;

public class OptimizerValueGenerator extends CodeGenerator {
    public OptimizerValueGenerator() {
        super.code = new BlockCode();
        createValueOptimizerCode();
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createValueOptimizerCode() {
        super.code.workCode = String.format(
                """
                def create_model(trial:Trial) -> Model:
                    optimizer_function = trial.suggest_categorical(name = 'optimizer', choices = ['adam' , 'rmsprop'])
                    loss_function = trial.suggest_categorical(name = 'loss', choices = ['categorical_crossentropy', 'sparse_categorical_crossentropy'])
                    activation_function = trial.suggest_categorical(name = 'activation', choices = ['relu', 'softmax', 'sigmoid'])
                
                """);

    }
}
