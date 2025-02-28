package com.inteligr8.alfresco.asie.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.Action;
import com.inteligr8.solr.model.Cores;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ActionCoreResponse<T extends Action> extends BaseResponse {
	
	@JsonProperty(value = "action")
	private Cores<T> cores;
	
	public Cores<T> getCores() {
		return cores;
	}

}
