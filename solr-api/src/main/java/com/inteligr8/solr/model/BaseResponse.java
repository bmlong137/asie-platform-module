package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseResponse {
	
	@JsonProperty(access = Access.READ_ONLY)
	private ResponseHeader responseHeader;
	
	public ResponseHeader getResponseHeader() {
		return responseHeader;
	}
	
	protected void setResponseHeader(ResponseHeader responseHeader) {
		this.responseHeader = responseHeader;
	}

}
