package com.inteligr8.alfresco.asie.model.core;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Summary {
	
	private Map<String, Object> summary;
	
	@JsonAnyGetter
	public Map<String, Object> getSummary() {
		return summary;
	}
	
	@JsonAnySetter
	public void setSummary(Map<String, Object> summary) {
		this.summary = summary;
	}

}
