package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class ReportRequest extends JsonFormattedResponseRequest<ReportRequest> {
	
	private static final String ACTION = "report";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("core")
	private String core;
	
	@QueryParam("fromTime")
	private Long fromTime;
	
	@QueryParam("toTime")
	private Long toTime;
	
	@QueryParam("fromTx")
	private Integer fromTransactionId;
	
	@QueryParam("toTx")
	private Integer toTransactionId;
	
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
	
	public ReportRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public Long getFromTime() {
		return fromTime;
	}
	
	public void setFromTime(Long fromTime) {
		this.fromTime = fromTime;
	}
	
	public ReportRequest fromTime(Long fromTime) {
		this.fromTime = fromTime;
		return this;
	}
	
	public Long getToTime() {
		return toTime;
	}
	
	public void setToTime(Long toTime) {
		this.toTime = toTime;
	}
	
	public ReportRequest toTime(Long toTime) {
		this.toTime = toTime;
		return this;
	}
	
	public Integer getFromTransactionId() {
		return fromTransactionId;
	}
	
	public void setFromTransactionId(Integer fromTransactionId) {
		this.fromTransactionId = fromTransactionId;
	}
	
	public ReportRequest fromTransactionId(Integer fromTransactionId) {
		this.fromTransactionId = fromTransactionId;
		return this;
	}
	
	public Integer getToTransactionId() {
		return toTransactionId;
	}
	
	public void setToTransactionId(Integer toTransactionId) {
		this.toTransactionId = toTransactionId;
	}
	
	public ReportRequest toTransactionId(Integer toTransactionId) {
		this.toTransactionId = toTransactionId;
		return this;
	}

}
