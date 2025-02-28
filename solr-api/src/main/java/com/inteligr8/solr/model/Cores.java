package com.inteligr8.solr.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Cores<T> {
	
	private Map<String, T> cores = new HashMap<>();
	
	public T getByCore(String core) {
		return cores.get(core);
	}
	
	@JsonAnySetter
	public void addCore(String core, T value) {
		this.cores.put(core, value);
	}

}
