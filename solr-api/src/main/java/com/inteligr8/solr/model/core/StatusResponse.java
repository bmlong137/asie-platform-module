package com.inteligr8.solr.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.BaseResponse;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusResponse extends BaseResponse {
	
	@JsonProperty
	private Status status;
	
	public Status getStatus() {
		return status;
	}
	
	public void setStatus(Status status) {
		this.status = status;
	}

}
