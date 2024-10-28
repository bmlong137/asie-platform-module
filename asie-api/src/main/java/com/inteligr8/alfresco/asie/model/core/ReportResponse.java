package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.alfresco.asie.model.BaseResponse;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportResponse extends BaseResponse {
	
	@JsonProperty(access = Access.READ_ONLY)
	private Report report;
	
	public Report getReport() {
		return report;
	}
	
	protected void setReport(Report report) {
		this.report = report;
	}

}
