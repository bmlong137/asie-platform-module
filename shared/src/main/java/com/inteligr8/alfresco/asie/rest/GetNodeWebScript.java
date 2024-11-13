package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.model.ShardSet;
import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.alfresco.asie.model.ShardInstanceState;
import com.inteligr8.alfresco.asie.rest.model.NodeInfo;
import com.inteligr8.alfresco.asie.rest.model.NodeShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.rest.model.ShardSetInfo;

@Component(value = "webscript.com.inteligr8.alfresco.asie.node.get")
public class GetNodeWebScript extends AbstractAsieNodeWebScript {
    
    @Override
    protected void execute(WebScriptRequest req, WebScriptResponse res, SolrHost node, Map<ShardSet, Map<Integer, ShardInstanceState>> shardSetShardStates) throws IOException {
    	SolrShardHashSampleType sampleHashType = this.getOptionalQueryParameter(req, "sampleHashType", SolrShardHashSampleType.class);

		NodeInfo nodeResponse = NodeShardInfo.from(node);
    	
    	for (Entry<ShardSet, Map<Integer, ShardInstanceState>> shardSet : shardSetShardStates.entrySet()) {
    		Short maxShards = shardSet.getKey().getShards();
    		SolrShardHashTable<?> sampleHashTable = null;
    		if (sampleHashType != null && maxShards != null)
    			sampleHashTable = this.createSampleHashTable(sampleHashType, maxShards);

    		ShardSetInfo shardSetResponse = ShardSetInfo.from(shardSet.getKey());
    		
    		for (Entry<Integer, ShardInstanceState> shard : shardSet.getValue().entrySet()) {
    			ShardInfo shardResponse = ShardInfo.from(shard.getKey(), shard.getValue());
    			shardResponse.setShardSet(shardSetResponse);
    			if (sampleHashTable != null)
    				this.addShardHashSamples(shardResponse, sampleHashTable);
    			
    			nodeResponse.getShards().put(shardResponse.getId(), shardResponse);
    		}
    	}

		res.setContentType("application/json");
		res.setContentEncoding("utf-8");
		this.getObjectMapper().writeValue(res.getWriter(), nodeResponse);
    }
    
}
