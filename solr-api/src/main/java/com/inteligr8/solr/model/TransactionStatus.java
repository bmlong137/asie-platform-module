package com.inteligr8.solr.model;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionStatus {
	
	@JsonProperty(value = "txInIndexNotInDb")
	private Map<String, Long> transactionIdToDeletedNodeCount;
	
	@JsonProperty(value = "duplicatedTx")
	private Map<String, Long> transactionIdToDuplicateNodeCount;
	
	@JsonProperty(value = "missingTx")
	private Map<String, Long> transactionIdToUnindexNodeCount;
	
	public Map<String, Long> getTransactionIdToDeletedNodeCount() {
		return transactionIdToDeletedNodeCount;
	}
	
	public Map<String, Long> getTransactionIdToDuplicateNodeCount() {
		return transactionIdToDuplicateNodeCount;
	}
	
	public Map<String, Long> getTransactionIdToUnindexNodeCount() {
		return transactionIdToUnindexNodeCount;
	}

}
