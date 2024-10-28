package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class PurgeRequest extends JsonFormattedResponseRequest<PurgeRequest> {
	
	private static final String ACTION = "purge";
	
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
	
	public PurgeRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public Integer getTransactionId() {
		return transactionId;
	}
	
	public void setTransactionId(Integer transactionId) {
		this.transactionId = transactionId;
	}
	
	public PurgeRequest withTransactionId(Integer transactionId) {
		this.transactionId = transactionId;
		return this;
	}
	
	public Integer getAclTransactionId() {
		return aclTransactionId;
	}
	
	public void setAclTransactionId(Integer aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
	}
	
	public PurgeRequest withAclTransactionId(Integer aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
		return this;
	}
	
	public Integer getNodeId() {
		return nodeId;
	}
	
	public void setNodeId(Integer nodeId) {
		this.nodeId = nodeId;
	}
	
	public PurgeRequest withNodeId(Integer nodeId) {
		this.nodeId = nodeId;
		return this;
	}
	
	public Integer getAclId() {
		return aclId;
	}
	
	public void setAclId(Integer aclId) {
		this.aclId = aclId;
	}
	
	public PurgeRequest withAclId(Integer aclId) {
		this.aclId = aclId;
		return this;
	}

}
