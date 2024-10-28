package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardState;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.shard.get")
public class GetShardWebScript extends AbstractAsieShardWebScript {

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res, Set<ShardState> registeredShardNodes) throws IOException {
		ShardState aRegisteredShardNode = registeredShardNodes.iterator().next();
		Shard registeredShard = aRegisteredShardNode.getShardInstance().getShard();
		int maxShards = registeredShard.getFloc().getNumberOfShards();

    	SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);
		SolrShardHashTable<?> sampleHashTable = sampleHashType == null ? null : this.createSampleHashTable(sampleHashType, maxShards);

		ShardInfo shard = new ShardInfo();
		shard.setId(registeredShard.getInstance());
		shard.setShardSet(new ShardSetInfo(registeredShard.getFloc(), aRegisteredShardNode));
		shard.setNodes(new TreeMap<>());
		if (sampleHashTable != null)
			this.addShardHashSamples(shard, sampleHashTable);
			
		for (ShardState registeredShardNode : registeredShardNodes) {
			if (shard.getTxsCompleted() == null || shard.getTxsCompleted().longValue() < registeredShardNode.getLastIndexedTxId()) {
				shard.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(registeredShardNode.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
				shard.setTxsCompleted(registeredShardNode.getLastIndexedTxId());
			}
			
			NodeInfo node = new ShardNodeInfo(registeredShardNode);
			shard.getNodes().put(node.getId(), node);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shard);
    }
    
}
