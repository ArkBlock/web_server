package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.codegenerator.codegenerator.CodeGenerator;

public class TrainOptimizerGenerator extends CodeGenerator {

    public TrainOptimizerGenerator() {
        super.code = new BlockCode();
        createTrainOptimizerCode();
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createTrainOptimizerCode() {
        super.code.importCode = """
                from keras import Model
                """;
        super.code.workCode = String.format(
                        """
                        
                        def objective(trial):
                            (x_train, y_train), (x_test, y_test) = load_data()
                        
                            model = create_model(trial)
                        
                            batch_size = trial.suggest_int('batch_size', 32, 128, step = 32)
                            epochs = trial.suggest_int('epochs', 5, 50)
                        
                            history = model.fit(x_train, y_train, batch_size=batch_size, epochs=epochs, verbose=1, validation_split=0.2)
                            _, accuracy = model.evaluate(x_test, y_test, verbose=0)
                        
                            val_loss = history.history['val_loss'][-1]
                            val_acc = history.history['val_accuracy'][-1]

                            sender.send_end(val_loss, accuracy, val_loss, val_acc)
                        
                            return accuracy
                        """);

    }
}
