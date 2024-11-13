package com.inteligr8.alfresco.asie.rest.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.alfresco.asie.model.SolrHost;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NodeShardInfo extends NodeInfo {
	
	public static NodeShardInfo from(SolrHost node) {
		return new NodeShardInfo(node);
	}
	
	@JsonProperty
	private Map<Integer, ShardInfo> shards;
	
	public NodeShardInfo() {
	}
	
	protected NodeShardInfo(SolrHost node) {
		super(node);
	}

}
