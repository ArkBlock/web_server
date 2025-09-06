package net.bit41.blockdata.blockdata;

public class BlockCode {
	public String importCode;
	public String workCode;

	public BlockCode(){
		importCode = "";
		workCode = "";
	}
	public BlockCode(String importCode , String workCode){
		this.importCode = importCode;
		this.workCode = workCode;
	}

	@Override
	public String toString() {
		return String.format("""
				%s
				%s
				""" , importCode , workCode);
	}
}
