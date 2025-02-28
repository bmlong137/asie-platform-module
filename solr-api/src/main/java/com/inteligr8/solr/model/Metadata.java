package com.inteligr8.solr.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Metadata {
	
	private Map<String, Object> metadata = new HashMap<>();
	
	public Map<String, Object> getAll() {
		return this.metadata;
	}
	
	public Object getByField(String field) {
		return this.metadata.get(field);
	}
	
	@JsonAnySetter
	public void setMetadata(String field, Object value) {
		this.metadata.put(field, value);
	}

}
