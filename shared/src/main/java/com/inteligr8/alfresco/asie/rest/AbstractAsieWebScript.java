package com.inteligr8.alfresco.asie.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.extensions.webscripts.WebScriptRequest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.service.ApiService;

public abstract class AbstractAsieWebScript extends AbstractWebScript {
    
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
    private ObjectMapper objectMapper;
	
	@Autowired
	private ApiService api;
    
    protected ObjectMapper getObjectMapper() {
		return this.objectMapper;
	}
    
    protected ApiService getApiService() {
    	return this.api;
    }
	
	protected String formulateSolrBaseUrl(WebScriptRequest req) {
		String hostname = this.getRequiredPathParameter(req, "hostname");
		Integer port = this.getOptionalPathParameter(req, "port", Integer.class);
		return this.api.formulateSolrBaseUrl(hostname, port);
	}
    
}
