package net.bit41.codemaker;

public class BasicCode {
	private BasicCode(){}
	private String importCode;

	public static BasicCode createBasicCode(){
		BasicCode basicCode = new BasicCode();
		basicCode.importCode = "from keras import Sequential\n" +
				"from keras import layers\n" +
				"model = Sequential()\n";
		return basicCode;
	}
	public String getCode(){
		return importCode;
	}
}
