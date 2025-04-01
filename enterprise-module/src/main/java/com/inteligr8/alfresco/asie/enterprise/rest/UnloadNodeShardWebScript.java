package com.inteligr8.alfresco.asie.enterprise.rest;

import org.alfresco.repo.index.shard.ShardState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.rest.model.NodeShardParameterSet;
import com.inteligr8.alfresco.asie.spi.ShardDiscoveryService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.nodeShard.delete")
public class UnloadNodeShardWebScript extends AbstractUnregisterNodeWebScript<NodeShardParameterSet> {
    
    @Autowired
    private ShardDiscoveryService sds;
	
	@Override
	protected NodeShardParameterSet createParameters(WebScriptRequest req, String nodeHostname, int nodePort) {
		String coreName = this.getRequiredPathParameter(req, "shardCore");
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		try {
			ShardSet shardSet = this.sds.findSetByCore(coreName);
			return new NodeShardParameterSet(nodeHostname, nodePort, shardSet, shardId);
		} catch (IllegalArgumentException iae) {
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), iae.getMessage());
		}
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
