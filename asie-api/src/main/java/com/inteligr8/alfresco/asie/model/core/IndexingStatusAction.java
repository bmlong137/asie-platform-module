package com.inteligr8.alfresco.asie.model.core;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inteligr8.solr.model.ResponseAction;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IndexingStatusAction extends ResponseAction {
	
	private Map<String, IndexingStatusMetadata> cores;

	@JsonAnyGetter
	public Map<String, IndexingStatusMetadata> getCores() {
		return cores;
	}
	
	@JsonAnySetter
	public void setCores(Map<String, IndexingStatusMetadata> cores) {
		this.cores = cores;
	}

}
