package com.inteligr8.alfresco.asie.rest.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.ShardSet;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PropertyHashShardSetInfo implements ResponseInfo {
	
	public static PropertyHashShardSetInfo from(ShardSet shardSet) {
		return new PropertyHashShardSetInfo(shardSet);
	}

	@JsonProperty	
	private String core;

	@JsonProperty	
	private String spec;

	@JsonProperty
	private Map<Object, ShardInfo> shards;
	
	public PropertyHashShardSetInfo() {
	}
	
	protected PropertyHashShardSetInfo(ShardSet shardSet) {
		this.core = shardSet.getCore();
		this.spec = shardSet.toSpec();
	}
	
	public String getCore() {
		return core;
	}
	
	public void setCore(String core) {
		this.core = core;
	}

	public String getSpec() {
		return this.spec;
	}

	public void setSpec(String spec) {
		this.spec = spec;
	}

	public Map<Object, ShardInfo> getShards() {
		return shards;
	}

	public void setShards(Map<Object, ShardInfo> shards) {
		this.shards = shards;
	}

}
