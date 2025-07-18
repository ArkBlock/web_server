package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.codegenerator.codegenerator.CodeGenerator;

public class StudyOptimizerGenerator extends CodeGenerator {
    private final int n_trials;

    //----------------------------------------
    public StudyOptimizerGenerator(int n_trials, boolean isAccuracy) {
        super.code = new BlockCode();
        this.n_trials = n_trials;
        createStudyOptimizerCode(n_trials, isAccuracy);
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createStudyOptimizerCode(int n_trials, boolean isAccuracy) {
        super.code.importCode = """
                import optuna
                """;
        if(isAccuracy) {
            super.code.workCode = String.format(
                    """
                            
                            study = optuna.create_study(direction='maximize')
                            study.optimize(objective, n_trials=%d)
                            
                            print(f"Best Trial Value: {study.best_value}")
                            print("Best Hyperparameters:")
                            for key, value in study.best_trial.params.items():
                                print(f"  {key}: {value}")
                            
                            """, n_trials);
        }
        else{
            super.code.workCode = String.format(
                    """
                            
                            study = optuna.create_study(direction='minimize')
                            study.optimize(objective, n_trials=%d)
                            
                            print(f"Best Trial Value: {study.best_value}")
                            print("Best Hyperparameters:")
                            for key, value in study.best_trial.params.items():
                                print(f"  {key}: {value}")
                            
                            """, n_trials);
        }
    }
}

