package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.solr.model.ResponseAction;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RetryResponseAction extends ResponseAction {
	
	@JsonProperty(value = "alfresco", access = Access.READ_ONLY)
	private int[] nodeIds;
	
	public int[] getNodeIds() {
		return nodeIds;
	}
	
	public void setNodeIds(int[] nodeIds) {
		this.nodeIds = nodeIds;
	}

}
