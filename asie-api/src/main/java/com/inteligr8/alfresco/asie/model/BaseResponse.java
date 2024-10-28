package com.inteligr8.alfresco.asie.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

public class BaseResponse extends com.inteligr8.solr.model.BaseResponse {
	
	@JsonProperty(value = "STATUS", access = Access.READ_ONLY)
	private String reason;
	
	@JsonProperty(value = "exception", access = Access.READ_ONLY)
	private String exception;
	
	@JsonProperty(value = "msg", access = Access.READ_ONLY)
	private String message;
	
	public String getReason() {
		return reason;
	}
	
	protected void setReason(String reason) {
		this.reason = reason;
	}
	
	public String getException() {
		return exception;
	}
	
	protected void setException(String exception) {
		this.exception = exception;
	}
	
	public String getMessage() {
		return message;
	}
	
	protected void setMessage(String message) {
		this.message = message;
	}

}
