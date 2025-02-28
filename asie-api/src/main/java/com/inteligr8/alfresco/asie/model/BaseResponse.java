package com.inteligr8.alfresco.asie.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BaseResponse extends com.inteligr8.solr.model.BaseResponse {
	
	@JsonProperty(value = "STATUS")
	private String reason;
	
	@JsonProperty(value = "exception")
	private String exception;
	
	@JsonProperty(value = "msg")
	private String message;
	
	public String getReason() {
		return reason;
	}
	
	public String getException() {
		return exception;
	}
	
	public String getMessage() {
		return message;
	}

}
