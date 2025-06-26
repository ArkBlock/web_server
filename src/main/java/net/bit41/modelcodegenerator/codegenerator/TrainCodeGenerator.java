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
				train_data , train_data_val = train_test_split(train_data , test_size=0.2 , random_state=42)
				train_label , train_label_val = train_test_split(train_label , test_size=0.2 , random_state=42)
				prograss = ProgressCallback(train_data_val, train_label_val, sender)
				
				history = model.fit(
						train_data ,train_label ,epochs=%d , batch_size=%d,
						validation_data=(train_data_val,train_label_val), callbacks=[prograss]
				)
				
				history_dict = history.history
				loss = history_dict["loss"]
				val_loss = history_dict["val_loss"]
				acc = history_dict["accuracy"]
				val_acc = history_dict["val_accuracy"]
				""",epochs,batch_size);
	}
}
