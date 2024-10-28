package com.inteligr8.alfresco.asie.model.core;

import java.util.Collection;

import org.alfresco.service.cmr.repository.StoreRef;
import org.apache.commons.lang3.StringUtils;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class NewCoreRequest extends JsonFormattedResponseRequest<NewCoreRequest> {
	
	private static final String ACTION = "newCore";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("coreName")
	@Nonnull
	private String core;
	
	@QueryParam("storeRef")
	@Nonnull
	private StoreRef storeRef;
	
	@QueryParam("shardIds")
	private String shardIds;
	
	@QueryParam("numShards")
	private Integer shardCount;
	
	@QueryParam("template")
	private String template;
	
	@QueryParam("replicationFactor")
	private Integer replicationFactor;
	
	@QueryParam("nodeInstance")
	private Integer nodeId;
	
	@QueryParam("numNodes")
	private Integer nodeCount;
	
	public String getAction() {
		return action;
	}
	
	public void setAction(String action) {
		this.action = action;
	}
	
	public String getCore() {
		return core;
	}
	
	public void setCore(String core) {
		this.core = core;
	}
	
	public NewCoreRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public StoreRef getStoreRef() {
		return storeRef;
	}
	
	public void setStoreRef(StoreRef storeRef) {
		this.storeRef = storeRef;
	}
	
	public NewCoreRequest withStoreRef(StoreRef storeRef) {
		this.storeRef = storeRef;
		return this;
	}
	
	public String getShardIds() {
		return shardIds;
	}
	
	public void setShardIds(String shardIds) {
		this.shardIds = shardIds;
	}
	
	public NewCoreRequest withShardIds(Collection<String> shardIds) {
		this.shardIds = StringUtils.join(shardIds, ",");
		return this;
	}
	
	public Integer getShardCount() {
		return shardCount;
	}
	
	public void setShardCount(Integer shardCount) {
		this.shardCount = shardCount;
	}
	
	public NewCoreRequest withShardCount(Integer shardCount) {
		this.shardCount = shardCount;
		return this;
	}
	
	public String getTemplate() {
		return template;
	}
	
	public void setTemplate(String template) {
		this.template = template;
	}
	
	public NewCoreRequest withTemplate(String template) {
		this.template = template;
		return this;
	}
	
	public Integer getReplicationFactor() {
		return replicationFactor;
	}
	
	public void setReplicationFactor(Integer replicationFactor) {
		this.replicationFactor = replicationFactor;
	}
	
	public NewCoreRequest withReplicationFactor(Integer replicationFactor) {
		this.replicationFactor = replicationFactor;
		return this;
	}
	
	public Integer getNodeId() {
		return nodeId;
	}
	
	public void setNodeId(Integer nodeId) {
		this.nodeId = nodeId;
	}
	
	public NewCoreRequest withNodeId(Integer nodeId) {
		this.nodeId = nodeId;
		return this;
	}
	
	public Integer getNodeCount() {
		return nodeCount;
	}
	
	public void setNodeCount(Integer nodeCount) {
		this.nodeCount = nodeCount;
	}
	
	public NewCoreRequest withNodeCount(Integer nodeCount) {
		this.nodeCount = nodeCount;
		return this;
	}

}
