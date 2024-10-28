package com.inteligr8.solr.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorMetadata {
	
	@JsonProperty
	private List<String> metadata;
	
	@JsonProperty("msg")
	private String message;
	
	@JsonProperty
	private Integer code;
	
	@JsonProperty("trace")
	private String stacktrace;
	
	public List<String> getMetadata() {
		return metadata;
	}
	
	public String getMessage() {
		return message;
	}
	
	public String getStacktrace() {
		return stacktrace;
	}
	
	public Integer getCode() {
		return code;
	}

}
