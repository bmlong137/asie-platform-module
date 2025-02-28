package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.Action;
import com.inteligr8.solr.model.TransactionStatus;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FixAction extends Action {
	
	@JsonProperty(value = "txToReindex")
	private TransactionStatus transactionStatus;
	
	@JsonProperty(value = "aclChangeSetToReindex")
	private TransactionStatus aclStatus;
	
	public TransactionStatus getTransactionStatus() {
		return transactionStatus;
	}
	
	public TransactionStatus getAclStatus() {
		return aclStatus;
	}

}
