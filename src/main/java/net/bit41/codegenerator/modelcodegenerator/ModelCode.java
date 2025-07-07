package net.bit41.codegenerator.modelcodegenerator;

public class ModelCode {
	private final String code;
	private final CodeLang codeLang;

	public ModelCode(String code, CodeLang codeLang) {
		this.code = code;
		this.codeLang = codeLang;
	}
	public String getCode() {
		return code;
	}
	public CodeLang getCodeLang() {
		return codeLang;
	}
}
