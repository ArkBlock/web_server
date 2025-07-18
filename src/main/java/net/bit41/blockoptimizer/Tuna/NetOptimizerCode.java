package net.bit41.blockoptimizer.Tuna;

import net.bit41.blockdata.blockdata.BlockCode;

import java.util.List;

public class NetOptimizerCode extends CodeGenerator {

    //----------------------------------------
    public NetOptimizerCode() {
        super.code = new BlockCode();
        createNetCode();
    }

    //----------------------------------------
    @Override
    public BlockCode getCode() {
        return super.code;
    }

    //----------------------------------------
    private void createNetCode() {
        super.code.importCode = """
                from modules.api_sender import ApiSender
                
                sender = ApiSender()
                
                """;
        super.code.workCode = """
                loss, acc, val_loss, val_acc = study.best_value, study.best_trial.values[-2], study.best_trial.values[-1]  # best_trial.values는 [accuracy, val_loss, val_acc]
                
                sender.send_end(loss , acc , val_loss , val_acc)
                sender.close()
                """;
    }
}
