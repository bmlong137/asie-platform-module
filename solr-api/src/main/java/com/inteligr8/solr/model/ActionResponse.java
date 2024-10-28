package com.inteligr8.solr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ActionResponse<T extends ResponseAction> extends BaseResponse {
	
	@JsonProperty(access = Access.READ_ONLY)
	private T action;
	
	public T getAction() {
		return action;
	}
	
	protected void setAction(T action) {
		this.action = action;
	}

}
