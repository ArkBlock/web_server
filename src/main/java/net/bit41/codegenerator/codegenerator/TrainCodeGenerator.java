package net.bit41.codegenerator.codegenerator;

import net.bit41.blockdata.blockdata.BlockCode;
import net.bit41.codegenerator.ModelCode;
import net.bit41.codegenerator.ModelCodeGenerator;

public class TrainCodeGenerator extends CodeGenerator {

	private final int epochs;
	private final int batch_size;
	//----------------------------------------
	public TrainCodeGenerator(int epochs,int batch_size, boolean isTrain){
		super.code  = new BlockCode();
		this.epochs = epochs;
		this.batch_size = batch_size;
		createTrainCode(isTrain);
	}
	//----------------------------------------
	@Override
	public BlockCode getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createTrainCode(boolean isTrain){
		if(!isTrain) {
			super.code.importCode = """
				from modules.callback import ProgressCallbacks
				from sklearn.model_selection import train_test_split
				""";
		}
		else{
			super.code.importCode = """
			from sklearn.model_selection import train_test_split
			""";
		}
		if(!isTrain) {
			super.code.workCode = String.format("""
					
					train_data , train_data_val = train_test_split(train_data , test_size=0.2 , random_state=42)
					train_label , train_label_val = train_test_split(train_label , test_size=0.2 , random_state=42)
					progress = ProgressCallback(train_data_val, train_label_val, sender)
					
					history = model.fit(
							train_data ,train_label ,epochs=%d , batch_size=%d,
							validation_data=(train_data_val,train_label_val), callbacks=[progress]
					)
					
					history_dict = history.history
					loss = history_dict["loss"]
					val_loss = history_dict["val_loss"]
					acc = history_dict["accuracy"]
					val_acc = history_dict["val_accuracy"]
					
					""", epochs, batch_size);
		}
		else{
			super.code.workCode = String.format("""
					model.fit(train_data ,train_label ,epochs=%d , batch_size=%d, validation_split=0.2);					
					""",epochs , batch_size);
		}
	}
}
