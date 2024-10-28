package com.inteligr8.alfresco.asie.model.core;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Report {
	
	private Map<String, Map<String, Object>> report;
	
	@JsonAnyGetter
	public Map<String, Map<String, Object>> getReport() {
		return report;
	}
	
	@JsonAnySetter
	protected void setReport(Map<String, Map<String, Object>> report) {
		this.report = report;
	}

}
