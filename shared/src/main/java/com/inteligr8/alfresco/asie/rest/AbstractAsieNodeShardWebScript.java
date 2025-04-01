package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;

public abstract class AbstractAsieNodeShardWebScript extends AbstractAsieShardableWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public final void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		String nodeEndpoint = this.getRequiredPathParameter(req, "nodeEndpoint");
		int colon = nodeEndpoint.lastIndexOf(':');
		String nodeHostname = colon < 0 ? nodeEndpoint : nodeEndpoint.substring(0, colon);
		int nodePort = colon < 0 ? this.getApiService().getDefaultSolrPort() : Integer.parseInt(nodeEndpoint.substring(colon+1));

		String shardCore = this.getRequiredPathParameter(req, "shardCore", String.class);
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		this.execute(req, res, nodeHostname, nodePort, shardCore, shardId);
    }
    
    protected abstract void execute(WebScriptRequest req, WebScriptResponse res,
    		String nodeHostname, int nodePort, String shardCore, int shardId)
    				throws IOException;
    
}
