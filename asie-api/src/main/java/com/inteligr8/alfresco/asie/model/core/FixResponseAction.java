package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.solr.model.ResponseAction;
import com.inteligr8.solr.model.TransactionResponseStatus;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FixResponseAction extends ResponseAction {
	
	@JsonProperty(value = "txToReindex", access = Access.READ_ONLY)
	private TransactionResponseStatus transactionStatus;
	
	@JsonProperty(value = "aclChangeSetToReindex", access = Access.READ_ONLY)
	private TransactionResponseStatus aclStatus;
	
	public TransactionResponseStatus getTransactionStatus() {
		return transactionStatus;
	}
	
	protected void setTransactionStatus(TransactionResponseStatus transactionStatus) {
		this.transactionStatus = transactionStatus;
	}
	
	public TransactionResponseStatus getAclStatus() {
		return aclStatus;
	}
	
	protected void setAclStatus(TransactionResponseStatus aclStatus) {
		this.aclStatus = aclStatus;
	}

}
