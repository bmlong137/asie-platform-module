package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.BaseResponse;
import com.inteligr8.solr.model.Cores;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportResponse extends BaseResponse {
	
	@JsonProperty(required = true)
	private Cores<Report> cores;
	
	public Cores<Report> getCores() {
		return cores;
	}

}
