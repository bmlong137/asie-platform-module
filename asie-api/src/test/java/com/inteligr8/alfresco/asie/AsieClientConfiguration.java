package com.inteligr8.alfresco.asie;

import java.io.IOException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inteligr8.rs.AuthorizationFilter;
import com.inteligr8.rs.ClientJerseyConfiguration;

import jakarta.ws.rs.client.ClientRequestContext;

public class AsieClientConfiguration implements ClientJerseyConfiguration {
	
	private Logger logger = LoggerFactory.getLogger(AsieClientConfiguration.class);
	private String baseUrl = "http://locahost:8983/solr";
	private String searchSecret = "alfresco-secret";
	
	@Override
	public String getBaseUrl() {
		return this.baseUrl;
	}
	
	public AsieClientConfiguration withBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
		return this;
	}
	
	public AsieClientConfiguration withHostname(String hostname) {
		this.baseUrl = "http://" + hostname + ":8983/solr";
		return this;
	}
	
	public AsieClientConfiguration withSearchSecret(String searchSecret) {
		this.searchSecret = searchSecret;
		return this;
	}
	
	@Override
	public AuthorizationFilter createAuthorizationFilter() {
		if (this.searchSecret == null)
			return null;
		
		return new AuthorizationFilter() {
			@Override
			public void filter(ClientRequestContext requestContext) throws IOException {
				logger.trace("Adding ASIE secret for authorization ...");
				requestContext.getHeaders().addAll("X-Alfresco-Search-Secret", Arrays.asList(searchSecret));
			}
		};
	}

}
