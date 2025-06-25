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
				model.fit(train_data ,train_label ,epochs=%d , batch_size=%d, validation_split=0.2)
				loss, acc , val_loss , val_acc = model.evaluate(test_data, test_label)
				""",epochs,batch_size);
	}
}
