package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;

import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardState;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.node.get")
public class GetNodeWebScript extends AbstractAsieNodeWebScript {
    
    @Override
    protected void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> registeredNodeShards) throws IOException {
		ShardState anyRegisteredNodeShard = registeredNodeShards.iterator().next();
		ShardInstance registeredNode = anyRegisteredNodeShard.getShardInstance();
		int maxShards = registeredNode.getShard().getFloc().getNumberOfShards();

    	SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);
		SolrShardHashTable<?> sampleHashTable = sampleHashType == null ? null : this.createSampleHashTable(sampleHashType, maxShards);

		NodeInfo node = new NodeShardInfo(registeredNode);
		
		for (ShardState registeredNodeShard : registeredNodeShards) {
			ShardInfo shard = new ShardInfo();
			shard.setId(registeredNodeShard.getShardInstance().getShard().getInstance());
			shard.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(registeredNodeShard.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
			shard.setTxsCompleted(registeredNodeShard.getLastIndexedTxId());
			
			shard.setShardSet(new ShardSetInfo(registeredNodeShard.getShardInstance().getShard().getFloc(), registeredNodeShard));
			if (sampleHashTable != null)
				this.addShardHashSamples(shard, sampleHashTable);
			
			node.getShards().put(shard.getId(), shard);
		}

		res.setContentType("application/json");
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), node);
    }
    
}
