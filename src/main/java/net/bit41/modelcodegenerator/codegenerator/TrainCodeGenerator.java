package net.bit41.modelcodegenerator.codegenerator;

import net.bit41.modelcodegenerator.modeldto.ModelConfig;

public class TrainCodeGenerator extends CodeGenerator {

	public int epochs;
	public int batch_size;
	//----------------------------------------
	public TrainCodeGenerator(int epochs,int batch_size){
		this.epochs = epochs;
		this.batch_size = batch_size;
		createTrainCode();
	}
	//----------------------------------------
	@Override
	public String getCode() {
		return super.code;
	}
	//----------------------------------------
	private void createTrainCode(){
		super.code = String.format("""
				history = model.fit(train_data ,train_label ,epochs=%d , batch_size=%d, validation_split=0.2)
				history_dict = history.history
				
				loss = history_dict["loss"]
				val_loss = history_dict["val_loss"]
				acc = history_dict["accuracy"]
				val_acc = history_dict["val_accuracy"]
				""",epochs,batch_size);
	}
}
