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
	private Long transactionId;
	
	@QueryParam("acltxid")
	private Long aclTransactionId;
	
	@QueryParam("nodeId")
	private Long nodeId;
	
	@QueryParam("aclid")
	private Long aclId;
	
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
	
	public Long getTransactionId() {
		return transactionId;
	}
	
	public void setTransactionId(Long transactionId) {
		this.transactionId = transactionId;
	}
	
	public PurgeRequest withTransactionId(Long transactionId) {
		this.transactionId = transactionId;
		return this;
	}
	
	public Long getAclTransactionId() {
		return aclTransactionId;
	}
	
	public void setAclTransactionId(Long aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
	}
	
	public PurgeRequest withAclTransactionId(Long aclTransactionId) {
		this.aclTransactionId = aclTransactionId;
		return this;
	}
	
	public Long getNodeId() {
		return nodeId;
	}
	
	public void setNodeId(Long nodeId) {
		this.nodeId = nodeId;
	}
	
	public PurgeRequest withNodeId(Long nodeId) {
		this.nodeId = nodeId;
		return this;
	}
	
	public Long getAclId() {
		return aclId;
	}
	
	public void setAclId(Long aclId) {
		this.aclId = aclId;
	}
	
	public PurgeRequest withAclId(Long aclId) {
		this.aclId = aclId;
		return this;
	}

}
