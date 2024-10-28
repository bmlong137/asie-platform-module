package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExceptionResponse extends BaseResponse {
	
	@JsonProperty
	private ErrorMetadata error;
	
	public ErrorMetadata getError() {
		return error;
	}

}
