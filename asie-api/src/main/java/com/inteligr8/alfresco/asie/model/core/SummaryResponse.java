package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.BaseResponse;
import com.inteligr8.solr.model.Cores;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SummaryResponse extends BaseResponse {
	
	@JsonProperty(value = "Summary", required = true)
	private Cores<Summary> cores;
	
	public Cores<Summary> getCores() {
		return cores;
	}

}
