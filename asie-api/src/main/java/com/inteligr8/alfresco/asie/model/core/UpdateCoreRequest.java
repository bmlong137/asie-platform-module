package com.inteligr8.alfresco.asie.model.core;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class UpdateCoreRequest extends JsonFormattedResponseRequest<UpdateCoreRequest> {
	
	private static final String ACTION = "updateCore";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	@QueryParam("coreName")
	@Nonnull
	private String core;
	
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
	
	public UpdateCoreRequest withCore(String core) {
		this.core = core;
		return this;
	}

}
