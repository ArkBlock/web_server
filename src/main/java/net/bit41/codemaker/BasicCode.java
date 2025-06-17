package net.bit41.codemaker;

public class BasicCode {
	private BasicCode(){}
	private String importCode;

	public static BasicCode createBasicCode(){
		BasicCode basicCode = new BasicCode();
		basicCode.importCode = "from tensorflow import keras\n" +
				"from tensorflow.keras import layers\n"+
				"model = keras.Sequential()\n";
		return basicCode;
	}

	public String getCode(){
		return importCode;
	}
}
