package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class ReindexRequest extends JsonFormattedResponseRequest<ReindexRequest> {
	
	private static final String ACTION = "reindex";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("core")
	private String core;
	
	@QueryParam("txid")
	private Integer transactionId;
	
	@QueryParam("acltxid")
	private Integer aclTransactionId;
	
	@QueryParam("nodeId")
	private Integer nodeId;
	
	@QueryParam("aclid")
	private Integer aclId;
	
	@QueryParam("query")
	private String query;
	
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
	
	public ReindexRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public Integer getTransactionId() {
		return transactionId;
	}
	
	public void setTransactionId(Integer transactionId) {
		this.transactionId = transactionId;
	}
	
	public ReindexRequest withTransactionId(Integer transactionId) {
		this.transactionId = transactionId;
		return this;
	}
	
	public Integer getAclTransactionId() {
		return aclTransactionId;
	}
	
	public void setAclTransactionId(Integer aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
	}
	
	public ReindexRequest withAclTransactionId(Integer aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
		return this;
	}
	
	public Integer getNodeId() {
		return nodeId;
	}
	
	public void setNodeId(Integer nodeId) {
		this.nodeId = nodeId;
	}
	
	public ReindexRequest withNodeId(Integer nodeId) {
		this.nodeId = nodeId;
		return this;
	}
	
	public Integer getAclId() {
		return aclId;
	}
	
	public void setAclId(Integer aclId) {
		this.aclId = aclId;
	}
	
	public ReindexRequest withAclId(Integer aclId) {
		this.aclId = aclId;
		return this;
	}
	
	public String getQuery() {
		return query;
	}
	
	public void setQuery(String query) {
		this.query = query;
	}
	
	public ReindexRequest withQuery(String query) {
		this.query = query;
		return this;
	}

}
