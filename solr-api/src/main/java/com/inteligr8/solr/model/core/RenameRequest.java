package com.inteligr8.solr.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class RenameRequest extends JsonFormattedResponseRequest<RenameRequest> {
	
	private static final String ACTION = "RENAME";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("core")
	@Nonnull
	private String core;
	
	@QueryParam("other")
	@Nonnull
	private String newCore;
	
	@QueryParam("async")
	private String requestId;
	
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
	
	public RenameRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public String getNewCore() {
		return newCore;
	}
	
	public void setNewCore(String newCore) {
		this.newCore = newCore;
	}
	
	public RenameRequest withNewCore(String newCore) {
		this.newCore = newCore;
		return this;
	}
	
	public String getRequestId() {
		return requestId;
	}
	
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	
	public RenameRequest withRequestId(String requestId) {
		this.requestId = requestId;
		return this;
	}

}
