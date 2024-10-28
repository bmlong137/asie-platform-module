package com.inteligr8.alfresco.asie.enterprise.rest;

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
import com.inteligr8.alfresco.asie.enterprise.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardNodeInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.shards.get")
public class GetShardsWebScript extends AbstractAsieEnterpriseWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");
		
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.getShardRegistry().getFlocs();
		if (flocs.isEmpty())
			throw new WebScriptException(HttpStatus.NO_CONTENT.value(), "There are no ASIE shards registred with ACS");

		SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);

		Map<String, ShardSetInfo> shardSets = new TreeMap<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			int maxShards = floc.getKey().getNumberOfShards();
			ShardState anyShardNode = this.getAnyShardNode(floc.getValue());
			ShardSetInfo shardSet = new ShardSetInfo(floc.getKey(), anyShardNode);
			shardSet.setShards(new TreeMap<>());

			SolrShardHashTable<?> sampleHashTable = sampleHashType == null ? null : this.createSampleHashTable(sampleHashType, maxShards);
			
			for (Entry<Shard, Set<ShardState>> registeredShard : floc.getValue().entrySet()) {
				ShardInfo shard = new ShardInfo();
				shard.setId(registeredShard.getKey().getInstance());
				shard.setNodes(new TreeMap<>());
				
				for (ShardState registeredShardNode : registeredShard.getValue()) {
					if (shard.getTxsCompleted() == null || shard.getTxsCompleted().longValue() < registeredShardNode.getLastIndexedTxId()) {
						shard.setLatestTx(OffsetDateTime.ofInstant(Instant.ofEpochMilli(registeredShardNode.getLastIndexedTxCommitTime()), ZoneOffset.UTC));
						shard.setTxsCompleted(registeredShardNode.getLastIndexedTxId());
					}
					
					NodeInfo node = new ShardNodeInfo(registeredShardNode);
					shard.getNodes().put(node.getId(), node);
				}

				if (sampleHashTable != null)
					this.addShardHashSamples(shardSet, shard, sampleHashTable);
				shardSet.getShards().put(shard.getId(), shard);
			}
			
			shardSets.put(shardSet.getMethodSpec(), shardSet);
		}

		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), shardSets);
    }
    
    private ShardState getAnyShardNode(Map<Shard, Set<ShardState>> shards) {
    	for (Set<ShardState> shardNodes : shards.values())
    		for (ShardState shardNode : shardNodes)
    			return shardNode;
    	return null;
    }
    
}
