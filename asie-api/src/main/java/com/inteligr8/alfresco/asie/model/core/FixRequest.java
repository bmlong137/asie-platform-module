package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class FixRequest extends JsonFormattedResponseRequest<FixRequest> {
	
	private static final String ACTION = "fix";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("core")
	private String core;
	
	@QueryParam("dryRun")
	private Boolean dryRun;
	
	@QueryParam("fromTxCommitTime")
	private Long fromTransactionCommitTime;
	
	@QueryParam("toTxCommitTime")
	private Long toTransactionCommitTime;
	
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
	
	public FixRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public Boolean getDryRun() {
		return dryRun;
	}
	
	public void setDryRun(Boolean dryRun) {
		this.dryRun = dryRun;
	}
	
	public FixRequest dryRun(boolean dryRun) {
		this.dryRun = dryRun;
		return this;
	}
	
	public Long getFromTransactionCommitTime() {
		return fromTransactionCommitTime;
	}
	
	public void setFromTransactionCommitTime(Long fromTransactionCommitTime) {
		this.fromTransactionCommitTime = fromTransactionCommitTime;
	}
	
	public FixRequest fromTransactionCommitTime(Long fromTransactionCommitTime) {
		this.fromTransactionCommitTime = fromTransactionCommitTime;
		return this;
	}
	
	public Long getToTransactionCommitTime() {
		return toTransactionCommitTime;
	}
	
	public void setToTransactionCommitTime(Long toTransactionCommitTime) {
		this.toTransactionCommitTime = toTransactionCommitTime;
	}
	
	public FixRequest toTransactionCommitTime(Long toTransactionCommitTime) {
		this.toTransactionCommitTime = toTransactionCommitTime;
		return this;
	}

}
