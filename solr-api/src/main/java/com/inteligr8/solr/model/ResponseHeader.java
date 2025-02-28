package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseHeader {
	
	@JsonProperty(value = "QTime", required = true)
	private long executionTimeInMilliseconds;
	
	@JsonProperty(required = true)
	private int status;
	
	public long getExecutionTimeInMilliseconds() {
		return executionTimeInMilliseconds;
	}
	
	public int getStatus() {
		return status;
	}

}
