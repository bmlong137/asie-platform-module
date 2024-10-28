package com.inteligr8.alfresco.asie.enterprise.model;

import com.inteligr8.alfresco.asie.model.NodeParameterSet;

public class NodeShardParameterSet extends NodeParameterSet {
	
	private ShardSet shardSet;
	private int shardId;
	
	public NodeShardParameterSet(String nodeHostname, int nodePort, ShardSet shardSet, int shardId) {
		super(nodeHostname, nodePort);
		this.shardSet = shardSet;
		this.shardId = shardId;
	}
	
	public ShardSet getShardSet() {
		return shardSet;
	}
	
	public int getShardId() {
		return shardId;
	}

}
