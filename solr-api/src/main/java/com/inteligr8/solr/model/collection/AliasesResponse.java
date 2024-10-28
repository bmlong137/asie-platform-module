package com.inteligr8.solr.model.collection;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.solr.model.BaseResponse;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AliasesResponse extends BaseResponse {
	
	@JsonProperty(access = Access.READ_ONLY)
	private Map<String, String> aliases;
	
	public Map<String, String> getAliases() {
		return aliases;
	}
	
	protected void setAliases(Map<String, String> aliases) {
		this.aliases = aliases;
	}

}
