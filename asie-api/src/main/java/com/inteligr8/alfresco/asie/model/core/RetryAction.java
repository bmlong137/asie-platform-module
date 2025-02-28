package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.Action;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RetryAction extends Action {
	
	@JsonProperty(value = "alfresco")
	private int[] nodeIds;
	
	public int[] getNodeIds() {
		return nodeIds;
	}

}
