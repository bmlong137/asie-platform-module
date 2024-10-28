package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.util.Set;

import org.alfresco.repo.index.shard.ShardState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import com.inteligr8.alfresco.asie.enterprise.service.ShardDiscoveryService;

public abstract class AbstractAsieNodeWebScript extends AbstractAsieEnterpriseWebScript {
    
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
		int nodePort = colon < 0 ? this.getDefaultSolrPort() : Integer.parseInt(nodeEndpoint.substring(colon+1));
		
		this.execute(req, res, nodeHostname, nodePort);
    }
    
    protected void execute(WebScriptRequest req, WebScriptResponse res, String nodeHostname, int nodePort) throws IOException {
		this.logger.trace("execute({}, {})", nodeHostname, nodePort);
		
		Set<ShardState> shardsOnNode = this.sds.findByNode(nodeHostname, nodePort);
		if (shardsOnNode == null || shardsOnNode.isEmpty())
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE node could not be found");
		
		this.execute(req, res, shardsOnNode);
    }
    
    protected void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> registeredNodeShards) throws IOException {
		this.logger.trace("execute({})", registeredNodeShards.size());
    	// made to be optionally overridden
    }
    
}
