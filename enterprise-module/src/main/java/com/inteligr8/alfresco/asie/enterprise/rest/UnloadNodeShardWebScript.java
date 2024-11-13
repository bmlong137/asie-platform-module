package com.inteligr8.alfresco.asie.enterprise.rest;

import org.alfresco.repo.index.shard.ShardState;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.rest.model.NodeShardParameterSet;

@Component(value = "webscript.com.inteligr8.alfresco.asie.nodeShard.delete")
public class UnloadNodeShardWebScript extends AbstractUnregisterNodeWebScript<NodeShardParameterSet> {
	
	@Override
	protected NodeShardParameterSet createParameters(WebScriptRequest req, String nodeHostname, int nodePort) {
		ShardSet shardSet = this.getRequiredPathParameter(req, "shardSet", ShardSet.class);
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		return new NodeShardParameterSet(nodeHostname, nodePort, shardSet, shardId);
	}
	
	@Override
	protected boolean matches(NodeShardParameterSet params, ShardState shardState) {
		if (!params.getShardSet().contains(shardState))
			return false;
		if (params.getShardId() != shardState.getShardInstance().getShard().getInstance())
			return false;
		
		return true;
    }
    
}
