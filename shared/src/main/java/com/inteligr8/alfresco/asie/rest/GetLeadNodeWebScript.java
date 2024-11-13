package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.List;

import org.alfresco.util.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.spi.ShardDiscoveryService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.leadNode.get")
public class GetLeadNodeWebScript extends AbstractAsieShardWebScript {
	
	@Autowired
	private ShardDiscoveryService sds;

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res, int shardId, ShardSet shardSet, List<Pair<SolrHost, ShardInstanceState>> nodeShardStates) throws IOException {
    	SolrHost latestNode = this.sds.computeLeadNode(nodeShardStates);
		if (latestNode == null)
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE node could not be found");
		
		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), latestNode.getSpec());
    }
    
}
