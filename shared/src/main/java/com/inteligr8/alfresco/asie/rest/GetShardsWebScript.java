package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.shards.get")
public class GetShardsWebScript extends AbstractAsieShardableWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");
		
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.getShardRegistry().getFlocs();
		if (flocs.isEmpty())
			throw new WebScriptException(HttpStatus.NO_CONTENT.value(), "There are no ASIE shards registred with ACS");

		SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);

		Map<String, ShardSetInfo> shardSetsResponse = new TreeMap<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			ShardState anyShardNode = this.getAnyShardNode(floc.getValue());
			ShardSet shardSet = ShardSet.from(floc.getKey(), anyShardNode);
			ShardSetInfo shardSetResponse = ShardSetInfo.from(shardSet);
			shardSetResponse.setShards(new TreeMap<>());
			
			Short maxShards = shardSet.getShards();
			SolrShardHashTable<?> sampleHashTable = null;
			if (sampleHashType != null && maxShards != null)
				sampleHashTable = this.createSampleHashTable(sampleHashType, maxShards);
			
			for (Entry<Shard, Set<ShardState>> registeredShard : floc.getValue().entrySet()) {
				ShardInfo shardResponse = ShardInfo.from(registeredShard.getKey().getInstance());
				shardResponse.setNodes(new TreeMap<>());
				
				for (ShardState registeredShardNode : registeredShard.getValue()) {
					if (shardResponse.getTxsCompleted() == null || shardResponse.getTxsCompleted().longValue() < registeredShardNode.getLastIndexedTxId()) {
						shardResponse.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(registeredShardNode.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
						shardResponse.setTxsCompleted(registeredShardNode.getLastIndexedTxId());
					}
					
					SolrHost node = SolrHost.from(registeredShardNode.getShardInstance());
					ShardInstanceState nodeShardState = ShardInstanceState.from(registeredShardNode);
					NodeInfo nodeResponse = ShardNodeInfo.from(node, nodeShardState);
					shardResponse.getNodes().put(nodeResponse.getId(), nodeResponse);
				}

				if (sampleHashTable != null)
					this.addShardHashSamples(shardSetResponse, shardResponse, sampleHashTable);
				shardSetResponse.getShards().put(shardResponse.getId(), shardResponse);
			}
			
			shardSetsResponse.put(shardSetResponse.getSpec(), shardSetResponse);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shardSetsResponse);
    }
    
    private ShardState getAnyShardNode(Map<Shard, Set<ShardState>> shards) {
    	for (Set<ShardState> shardNodes : shards.values())
    		for (ShardState shardNode : shardNodes)
    			return shardNode;
    	return null;
    }
    
}
