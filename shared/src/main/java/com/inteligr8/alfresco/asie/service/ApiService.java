package com.inteligr8.alfresco.asie.service;

import java.io.IOException;
import java.net.URL;

import org.alfresco.repo.index.shard.ShardInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.model.SolrHost;
import com.inteligr8.rs.AuthorizationFilter;
import com.inteligr8.rs.Client;
import com.inteligr8.rs.ClientCxfConfiguration;
import com.inteligr8.rs.ClientCxfImpl;

import jakarta.ws.rs.client.ClientRequestContext;

@Component
public class ApiService implements InitializingBean {

	public static final String SOLR_CORE = "alfresco";
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Value("${solr.secureComms}")
	private String solrSecureComms;
	
	@Value("${solr.port}")
	private int solrPort;
	
	@Value("${solr.port.ssl}")
	private int solrSslPort;
	
	@Value("${solr.sharedSecret.header}")
	private String solrSharedSecretHeader;
	
	@Value("${solr.sharedSecret}")
	private String solrSharedSecret;
	
	@Value("${inteligr8.asie.basePath}")
	private String solrBaseUrl;
	
	@Value("${inteligr8.asie.reconciliation.nodesChunkSize:250}")
	private int nodesChunkSize;
	
	@Override
	public void afterPropertiesSet() throws Exception {
		this.solrSharedSecret = StringUtils.trimToNull(this.solrSharedSecret);
	}
    
    public <T> T createApi(String hostname, int port, Class<T> apiClass) {
    	String solrBaseUrl = this.formulateSolrBaseUrl(hostname, port);
    	this.logger.trace("Using Solr base URL: {}", solrBaseUrl);
    	return this.createApi(solrBaseUrl, apiClass);
    }
    
    public <T> T createApi(ShardInstance instance, Class<T> apiClass) {
    	URL url = SolrHost.from(instance).toUrl("http");
    	return this.createApi(url.toString(), apiClass);
    }
    
    public <T> T createApi(String solrBaseUrl, Class<T> apiClass) {
    	Client solrClient = this.createClient(solrBaseUrl);
    	return this.getApi(solrClient, apiClass);
    }
    
    public <T> T getApi(Client solrClient, Class<T> apiClass) {
		return solrClient.getApi(apiClass);
    }
    
    public boolean isSecure() {
		return "https".equals(this.solrSecureComms);
    }
    
    public int getDefaultSolrPort() {
    	return this.isSecure() ? this.solrSslPort : this.solrPort;
    }
	
    public String formulateSolrBaseUrl(String hostname, Integer port) {
		boolean isSsl = "https".equals(this.solrSecureComms);
		StringBuilder baseUrl = new StringBuilder(isSsl ? "https" : "http").append("://").append(hostname);
		baseUrl.append(':').append(port == null ? (isSsl ? this.solrSslPort : this.solrPort) : port);
		baseUrl.append(this.solrBaseUrl);
		return baseUrl.toString();
	}
	
    public Client createClient(final String baseUrl) {
		ClientCxfImpl client = new ClientCxfImpl(new ClientCxfConfiguration() {
			@Override
			public String getBaseUrl() {
				return baseUrl.toString();
			}
			
			@Override
			public AuthorizationFilter createAuthorizationFilter() {
				return solrSharedSecret == null ? null : new AuthorizationFilter() {
					@Override
					public void filter(ClientRequestContext requestContext) throws IOException {
						logger.debug("Adding authorization headers for ASIE shared auth: {}", solrSharedSecretHeader);
						requestContext.getHeaders().putSingle(solrSharedSecretHeader, solrSharedSecret);
					}
				};
			}
			
			@Override
			public boolean isDefaultBusEnabled() {
				return false;
			}
		});
		
		client.register();
		return client;
	}

}
