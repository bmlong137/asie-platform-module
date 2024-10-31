package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Set;

import org.alfresco.repo.index.shard.ShardState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.Node;
import com.inteligr8.alfresco.asie.service.ShardBackupService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.backupNode.get")
public class GetBackupNodeWebScript extends AbstractAsieShardWebScript {
    
    @Autowired
    private ShardBackupService sbs;

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> shardNodes) throws IOException {
		if (shardNodes.isEmpty())
			throw new WebScriptException(HttpStatus.NOT_FOUND.value(), "The ASIE shard state could not be found");
		
		Node node = this.sbs.fetchNode(shardNodes);

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), node.getId());
    }
    
}
