package com.inteligr8.solr.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionResponseStatus {
	
	@JsonProperty(value = "txInIndexNotInDb", access = Access.READ_ONLY)
	private Map<String, Long> transactionIdToDeletedNodeCount;
	
	@JsonProperty(value = "duplicatedTx", access = Access.READ_ONLY)
	private Map<String, Long> transactionIdToDuplicateNodeCount;
	
	@JsonProperty(value = "missingTx", access = Access.READ_ONLY)
	private Map<String, Long> transactionIdToUnindexNodeCount;
	
	public Map<String, Long> getTransactionIdToDeletedNodeCount() {
		return transactionIdToDeletedNodeCount;
	}
	
	protected void setTransactionIdToDeletedNodeCount(Map<String, Long> transactionIdToDeletedNodeCount) {
		this.transactionIdToDeletedNodeCount = transactionIdToDeletedNodeCount;
	}
	
	public Map<String, Long> getTransactionIdToDuplicateNodeCount() {
		return transactionIdToDuplicateNodeCount;
	}
	
	protected void setTransactionIdToDuplicateNodeCount(Map<String, Long> transactionIdToDuplicateNodeCount) {
		this.transactionIdToDuplicateNodeCount = transactionIdToDuplicateNodeCount;
	}
	
	public Map<String, Long> getTransactionIdToUnindexNodeCount() {
		return transactionIdToUnindexNodeCount;
	}
	
	protected void setTransactionIdToUnindexNodeCount(Map<String, Long> transactionIdToUnindexNodeCount) {
		this.transactionIdToUnindexNodeCount = transactionIdToUnindexNodeCount;
	}

}
