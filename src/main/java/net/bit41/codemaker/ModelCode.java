package net.bit41.codemaker;

public class ModelCode {
	private String code;
	private CodeLang codeLang;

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
