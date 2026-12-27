package com.bugbycode.binance.module.eoptions;

public enum EoptionSide {

	DEFAULT(""),
	CALL("C"),
	PUT("P");
	
	private String value;
	
	EoptionSide(String value) {
		this.value = value;
	}
	
	public static EoptionSide parse(String side) {
		EoptionSide result = EoptionSide.DEFAULT;
		if("C".equals(side.toUpperCase())) {
			result = CALL;
		} else if("P".equals(side.toUpperCase())) {
			result = PUT;
		}
		return result;
	}
	
	public String value() {
		return value;
	}
}
