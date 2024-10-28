package com.inteligr8.solr.model.collection;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class ReloadRequest extends JsonFormattedResponseRequest<ReloadRequest> {
	
	private static final String ACTION = "RELOAD";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("name")
	@Nonnull
	private String name;
	
	@QueryParam("async")
	private String requestId;
	
	public String getAction() {
		return action;
	}
	
	protected void setAction(String action) {
		this.action = action;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public ReloadRequest withName(String name) {
		this.name = name;
		return this;
	}
	
	public String getRequestId() {
		return requestId;
	}
	
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	
	public ReloadRequest withRequestId(String requestId) {
		this.requestId = requestId;
		return this;
	}

}
