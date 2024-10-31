package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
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
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.model.Node;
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

		Map<String, NodeInfo> nodes = new TreeMap<>();
		
		for (Entry<Floc, Map<Shard, Set<ShardState>>> floc : flocs.entrySet()) {
			int maxShards = floc.getKey().getNumberOfShards();
			
			SolrShardHashTable<?> sampleHashTable = sampleHashType == null ? null : this.createSampleHashTable(sampleHashType, maxShards);
			
			for (Entry<Shard, Set<ShardState>> registeredShards : floc.getValue().entrySet()) {
				for (ShardState registeredShardNode : registeredShards.getValue()) {
					String nodeId = new Node(registeredShardNode.getShardInstance()).getId();
					NodeInfo node = nodes.get(nodeId);
					if (node == null) {
						node = new NodeShardInfo(registeredShardNode.getShardInstance());
						nodes.put(node.getId(), node);
					}
					
					ShardInfo shard = new ShardInfo(registeredShardNode);
					shard.setShardSet(new ShardSetInfo(floc.getKey(), registeredShardNode));
					if (sampleHashTable != null)
						this.addShardHashSamples(shard, sampleHashTable);
					node.getShards().put(shard.getId(), shard);
				}
			}
		}

		res.setContentType("application/json");
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), nodes);
    }
    
}
