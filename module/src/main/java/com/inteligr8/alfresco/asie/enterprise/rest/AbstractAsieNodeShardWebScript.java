package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;

import com.inteligr8.alfresco.asie.enterprise.model.ShardSet;

public abstract class AbstractAsieNodeShardWebScript extends AbstractAsieEnterpriseWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public final void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		String nodeEndpoint = this.getRequiredPathParameter(req, "nodeEndpoint");
		int colon = nodeEndpoint.lastIndexOf(':');
		String nodeHostname = colon < 0 ? nodeEndpoint : nodeEndpoint.substring(0, colon);
		int nodePort = colon < 0 ? this.getDefaultSolrPort() : Integer.parseInt(nodeEndpoint.substring(colon+1));

		ShardSet shardSet = this.getRequiredPathParameter(req, "shardSet", ShardSet.class);
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		this.execute(req, res, nodeHostname, nodePort, shardSet, shardId);
    }
    
    protected abstract void execute(WebScriptRequest req, WebScriptResponse res,
    		String nodeHostname, int nodePort, ShardSet shardSet, int shardId)
    				throws IOException;
    
}
