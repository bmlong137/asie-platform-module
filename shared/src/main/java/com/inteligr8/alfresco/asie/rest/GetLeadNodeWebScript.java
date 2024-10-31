package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Set;

import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.Node;
import com.inteligr8.alfresco.asie.spi.ShardDiscoveryService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.leadNode.get")
public class GetLeadNodeWebScript extends AbstractAsieShardWebScript {
	
	@Autowired
	private ShardDiscoveryService sds;

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> shardNodesCache) throws IOException {
		if (shardNodesCache.isEmpty())
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard state could not be found");

    	ShardInstance latestNode = this.sds.computeLeadShard(shardNodesCache);
		if (latestNode == null)
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard state could not be found");
		
		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), new Node(latestNode).getId());
    }
    
}
