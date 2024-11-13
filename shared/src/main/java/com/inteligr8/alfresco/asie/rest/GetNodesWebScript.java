package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.Shard;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.rest.model.NodeShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.nodes.get")
public class GetNodesWebScript extends AbstractAsieShardableWebScript {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void executeAuthorized(WebScriptRequest req, WebScriptResponse res) throws IOException {
		this.logger.trace("execute()");
		
		Map<Floc, Map<Shard, Set<ShardState>>> flocs = this.getShardRegistry().getFlocs();
		if (flocs.isEmpty())
			throw new WebScriptException(HttpStatus.NO_CONTENT.value(), "There are no ASIE shards registred with ACS");

		SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);

		Map<String, NodeInfo> nodesResponse = new TreeMap<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			Short maxShards = floc.getKey().getShardMethod().equals(ShardMethodEnum.DB_ID_RANGE) ? null : (short) floc.getKey().getNumberOfShards();
			SolrShardHashTable<?> sampleHashTable = null;
			if (sampleHashType != null && maxShards != null)
				sampleHashTable = this.createSampleHashTable(sampleHashType, maxShards);
			
			ShardSetInfo shardSetResponse = null;
			
			for (Entry<Shard, Set<ShardState>> registeredShards : floc.getValue().entrySet()) {
				for (ShardState registeredShardNode : registeredShards.getValue()) {
					if (shardSetResponse == null) {
						ShardSet shardSet = ShardSet.from(floc.getKey(), registeredShardNode);
						shardSetResponse = ShardSetInfo.from(shardSet);
					}
					
					SolrHost node = SolrHost.from(registeredShardNode.getShardInstance());
					String nodeSpec = node.getSpec();
					NodeInfo nodeResponse = nodesResponse.get(nodeSpec);
					if (nodeResponse == null) {
						nodeResponse = NodeShardInfo.from(node);
						nodesResponse.put(nodeResponse.getId(), nodeResponse);
					}
					
					ShardInstanceState nodeShardState = ShardInstanceState.from(registeredShardNode);
					ShardInfo shardResponse = ShardInfo.from(registeredShards.getKey().getInstance(), nodeShardState);
					shardResponse.setShardSet(shardSetResponse);
					if (sampleHashTable != null)
						this.addShardHashSamples(shardResponse, sampleHashTable);
					nodeResponse.getShards().put(shardResponse.getId(), shardResponse);
				}
			}
		}

		res.setContentType("application/json");
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), nodesResponse);
    }
    
}
