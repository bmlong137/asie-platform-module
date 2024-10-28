package com.inteligr8.solr.model.collection;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class GetAliasesRequest extends JsonFormattedResponseRequest<GetAliasesRequest> {
	
	private static final String ACTION = "LISTALIASES";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	private String action = ACTION;
	
	public String getAction() {
		return action;
	}
	
	protected void setAction(String action) {
		this.action = action;
	}

}
