package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.List;

import org.alfresco.util.Pair;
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

public abstract class AbstractAsieShardWebScript extends AbstractAsieShardableWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private ShardDiscoveryService sds;

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		String coreName = this.getRequiredPathParameter(req, "shardCore");
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		try {
			ShardSet shardSet = this.sds.findSetByCore(coreName);
			if (shardSet == null)
				throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard set could not be found");
			
			List<Pair<SolrHost, ShardInstanceState>> nodeShardStates = this.sds.findNodeStatesByShard(shardSet, shardId);
			if (nodeShardStates == null || nodeShardStates.isEmpty())
				throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard could not be found");
			
			this.execute(req, res, shardId, shardSet, nodeShardStates);
		} catch (IllegalArgumentException iae) {
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), iae.getMessage());
		}
    }
    
    protected abstract void execute(WebScriptRequest req, WebScriptResponse res, int shardId, ShardSet shardSet, List<Pair<SolrHost, ShardInstanceState>> nodeShardStates) throws IOException;
    
}
