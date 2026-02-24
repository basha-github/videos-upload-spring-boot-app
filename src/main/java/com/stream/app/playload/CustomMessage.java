package com.stream.app.playload;

import lombok.*;

@Builder
public class CustomMessage {

    private String message;

    private boolean success = false;

	public CustomMessage() {
		super();
		// TODO Auto-generated constructor stub
	}

	public CustomMessage(String message, boolean success) {
		super();
		this.message = message;
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}
    
    
    
    
    
}
