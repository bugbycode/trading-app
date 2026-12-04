package com.bugbycode.exception;

/**
 * API请求异常类
 */
public class APIRequestException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private final String title;
	
	private final int code;
	
	public APIRequestException(String title, String message, int code) {
		super(message);
		this.title = title;
		this.code = code;
	}

	public String getTitle() {
		return title;
	}

	public int getCode() {
		return code;
	}
	
}
