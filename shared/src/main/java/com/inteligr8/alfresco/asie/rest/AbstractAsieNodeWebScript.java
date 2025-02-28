package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.spi.ShardDiscoveryService;

public abstract class AbstractAsieNodeWebScript extends AbstractAsieShardableWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private ShardDiscoveryService sds;

    @Override
    public final void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		String nodeEndpoint = this.getRequiredPathParameter(req, "nodeEndpoint");
		int colon = nodeEndpoint.lastIndexOf(':');
		String nodeHostname = colon < 0 ? nodeEndpoint : nodeEndpoint.substring(0, colon);
		nodeHostname = nodeHostname.replace('_', '.');
		int nodePort = colon < 0 ? this.getApiService().getDefaultSolrPort() : Integer.parseInt(nodeEndpoint.substring(colon+1));
		
		this.execute(req, res, nodeHostname, nodePort);
    }
    
    protected void execute(WebScriptRequest req, WebScriptResponse res, String nodeHostname, int nodePort) throws IOException {
		this.logger.trace("execute({}, {})", nodeHostname, nodePort);

		SolrHost node = this.sds.findNode(nodeHostname, nodePort);
		Map<ShardSet, Map<Integer, ShardInstanceState>> shardsOnNode = this.sds.findByNode(node);
		if (shardsOnNode == null || shardsOnNode.isEmpty())
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE node could not be found");
		
		this.execute(req, res, node, shardsOnNode);
    }
    
    protected void execute(WebScriptRequest req, WebScriptResponse res, SolrHost node, Map<ShardSet, Map<Integer, ShardInstanceState>> shardSetShardStates) throws IOException {
		this.logger.trace("execute({})", shardSetShardStates.size());
    	// made to be optionally overridden
    }
    
}
