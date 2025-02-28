package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseResponse {
	
	@JsonProperty(required = true)
	private ResponseHeader responseHeader;
	
	public ResponseHeader getResponseHeader() {
		return responseHeader;
	}

}
