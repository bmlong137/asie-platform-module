package com.inteligr8.solr.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.BaseResponse;
import com.inteligr8.solr.model.CoreMetadata;
import com.inteligr8.solr.model.Cores;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StatusResponse extends BaseResponse {
	
	@JsonProperty(value = "status", required = true)
	private Cores<CoreMetadata> cores;
	
	public Cores<CoreMetadata> getCores() {
		return cores;
	}

}
