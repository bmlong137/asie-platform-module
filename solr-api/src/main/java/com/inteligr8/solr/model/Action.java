package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Action {
	
	public enum Status {
		@JsonProperty("success")
		Success,
		@JsonProperty("scheduled")
		Scheduled,
		@JsonProperty("error")
		Error,
	}
	
	@JsonProperty
	private Status status;
	
	@JsonProperty
	private String errorMessage;
	
	public Status getStatus() {
		return status;
	}
	
	public String getErrorMessage() {
		return errorMessage;
	}

}
