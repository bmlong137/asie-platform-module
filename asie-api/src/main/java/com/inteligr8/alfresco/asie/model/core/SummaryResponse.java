package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.alfresco.asie.model.BaseResponse;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SummaryResponse extends BaseResponse {
	
	@JsonProperty(value = "Summary", access = Access.READ_ONLY)
	private Summary summary;
	
	public Summary getSummary() {
		return summary;
	}
	
	public void setSummary(Summary summary) {
		this.summary = summary;
	}

}
