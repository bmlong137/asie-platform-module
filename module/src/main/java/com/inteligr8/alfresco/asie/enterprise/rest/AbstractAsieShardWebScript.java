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

import com.inteligr8.alfresco.asie.enterprise.model.ShardSet;
import com.inteligr8.alfresco.asie.enterprise.service.ShardDiscoveryService;

public abstract class AbstractAsieShardWebScript extends AbstractAsieEnterpriseWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired
    private ShardDiscoveryService sds;

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");

		ShardSet shardSet = this.getRequiredPathParameter(req, "shardSet", ShardSet.class);
		this.logger.debug("Parsed shard set: {}", shardSet);
		int shardId = this.getRequiredPathParameter(req, "shardId", Integer.class);
		
		try {
			Set<ShardState> registeredShardNodes = this.sds.findByShard(shardSet, shardId);
			if (registeredShardNodes == null || registeredShardNodes.isEmpty())
				throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard set or shard could not be found");
			
			this.execute(req, res, registeredShardNodes);
		} catch (IllegalArgumentException iae) {
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), iae.getMessage());
		}
    }
    
    protected abstract void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> registeredShardNodes) throws IOException;
    
}
