package com.inteligr8.alfresco.asie.model.core;

import org.alfresco.service.cmr.repository.StoreRef;

import com.inteligr8.solr.model.JsonFormattedResponseRequest;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

public class NewDefaultIndexRequest extends JsonFormattedResponseRequest<NewDefaultIndexRequest> {
	
	private static final String ACTION = "newDefaultIndex";
	
	@QueryParam("action")
	@DefaultValue(ACTION)
	@Nonnull
	public String action = ACTION;
	
	@QueryParam("coreName")
	@Nonnull
	public String core;
	
	@QueryParam("storeRef")
	@Nonnull
	public StoreRef storeRef;
	
	@QueryParam("template")
	public String template;
	
	public String getAction() {
		return action;
	}
	
	protected void setAction(String action) {
		this.action = action;
	}
	
	public String getCore() {
		return core;
	}
	
	public void setCore(String core) {
		this.core = core;
	}
	
	public NewDefaultIndexRequest withCore(String core) {
		this.core = core;
		return this;
	}
	
	public StoreRef getStoreRef() {
		return storeRef;
	}
	
	public void setStoreRef(StoreRef storeRef) {
		this.storeRef = storeRef;
	}
	
	public NewDefaultIndexRequest withStoreRef(StoreRef storeRef) {
		this.storeRef = storeRef;
		return this;
	}
	
	public String getTemplate() {
		return template;
	}
	
	public void setTemplate(String template) {
		this.template = template;
	}
	
	public NewDefaultIndexRequest withTemplate(String template) {
		this.template = template;
		return this;
	}

}
