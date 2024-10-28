package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import org.alfresco.repo.security.authentication.AuthenticationUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.extensions.webscripts.AbstractWebScript;
import org.springframework.extensions.webscripts.Description.RequiredAuthentication;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.rs.AuthorizationFilter;
import com.inteligr8.rs.Client;
import com.inteligr8.rs.ClientCxfConfiguration;
import com.inteligr8.rs.ClientCxfImpl;

import jakarta.ws.rs.client.ClientRequestContext;
import net.sf.acegisecurity.GrantedAuthority;

public abstract class AbstractAsieWebScript extends AbstractWebScript implements InitializingBean {
	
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
	
	@Value("${inteligr8.asie.allowedAuthorities}")
	private String authorizedAuthoritiesStr;
	
	@Value("${inteligr8.asie.basePath}")
	private String solrBaseUrl;
    
	@Autowired
	@Qualifier(Constants.QUALIFIER_ASIE)
    private ObjectMapper objectMapper;
	
	private Set<String> authorizedAuthorities;
	
	@Override
	public void afterPropertiesSet() throws Exception {
		this.authorizedAuthorities = new HashSet<>();
		String[] authorities = this.authorizedAuthoritiesStr.split(",");
		for (String authority : authorities) {
			authority = StringUtils.trimToNull(authority);
			if (authority != null)
				this.authorizedAuthorities.add(authority);
		}
		
		if (this.authorizedAuthorities.isEmpty())
			this.logger.warn("All authenticated users will be authorized to access ASIE web scripts");
		
		this.solrSharedSecret = StringUtils.trimToNull(this.solrSharedSecret);
	}
	
	@Override
	public final void execute(WebScriptRequest request, WebScriptResponse response) throws IOException {
		if (RequiredAuthentication.user.equals(this.getDescription().getRequiredAuthentication())) {
			if (!this.isAuthorized())
				throw new WebScriptException(HttpStatus.FORBIDDEN.value(), "You are not authorized for access this resource.");
		}
		
		this.executeAuthorized(request, response);
	}
	
	private boolean isAuthorized() {
		if (this.authorizedAuthorities.contains(AuthenticationUtil.getFullyAuthenticatedUser()))
			return true;
		for (GrantedAuthority auth : AuthenticationUtil.getFullAuthentication().getAuthorities()) {
			if (this.authorizedAuthorities.contains(auth.getAuthority()))
				return true;
		}
		
		return false;
	}
	
	public abstract void executeAuthorized(WebScriptRequest request, WebScriptResponse response) throws IOException;
    
    public ObjectMapper getObjectMapper() {
		return objectMapper;
	}
    
    protected CoreAdminApi createApi(String hostname, int port) {
    	String solrBaseUrl = this.formulateSolrBaseUrl(hostname, port);
    	this.logger.trace("Using Solr base URL: {}", solrBaseUrl);
    	Client solrClient = this.createClient(solrBaseUrl);
    	return this.getApi(solrClient);
    }
    
    protected CoreAdminApi getApi(Client solrClient) {
		return solrClient.getApi(CoreAdminApi.class);
    }
    
    protected int getDefaultSolrPort() {
		boolean isSsl = "https".equals(this.solrSecureComms);
    	return isSsl ? this.solrSslPort : this.solrPort;
    }
	
	protected String formulateSolrBaseUrl(WebScriptRequest req) {
		String hostname = this.getRequiredPathParameter(req, "hostname");
		Integer port = this.getOptionalPathParameter(req, "port", Integer.class);
		return this.formulateSolrBaseUrl(hostname, port);
	}
	
	protected String formulateSolrBaseUrl(String hostname, Integer port) {
		boolean isSsl = "https".equals(this.solrSecureComms);
		StringBuilder baseUrl = new StringBuilder(isSsl ? "https" : "http").append("://").append(hostname);
		baseUrl.append(':').append(port == null ? (isSsl ? this.solrSslPort : this.solrPort) : port);
		baseUrl.append(this.solrBaseUrl);
		return baseUrl.toString();
	}
	
	protected Client createClient(final String baseUrl) {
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
	
	protected String getRequiredPathParameter(WebScriptRequest req, String pathParamName) {
		String pathParamValue = this.getOptionalPathParameter(req, pathParamName);
		if (pathParamValue == null)
			throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The '" + pathParamName + "' path parameter is required");
		return pathParamValue;
	}
	
	protected <T> T getRequiredPathParameter(WebScriptRequest req, String pathParamName, Class<T> type) {
		T pathParamValue = this.getOptionalPathParameter(req, pathParamName, type);
		if (pathParamValue == null)
			throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The '" + pathParamName + "' path parameter is required");
		return pathParamValue;
	}
	
	protected String getOptionalPathParameter(WebScriptRequest req, String pathParamName) {
		return StringUtils.trimToNull(req.getServiceMatch().getTemplateVars().get(pathParamName));
	}
	
	protected <T> T getOptionalPathParameter(WebScriptRequest req, String pathParamName, Class<T> type) {
		String str = StringUtils.trimToNull(req.getServiceMatch().getTemplateVars().get(pathParamName));
		return this.getOptionalParameter(req, pathParamName, str, "path element", type);
	}
	
	protected String getOptionalQueryParameter(WebScriptRequest req, String queryParamName) {
		return StringUtils.trimToNull(req.getParameter(queryParamName));
	}
	
	protected <T> T getOptionalQueryParameter(WebScriptRequest req, String queryParamName, Class<T> type) {
		String str = StringUtils.trimToNull(req.getParameter(queryParamName));
		return this.getOptionalParameter(req, queryParamName, str, "query parameter", type);
	}
	
	protected <T> T getOptionalParameter(WebScriptRequest req, String paramName, String paramValue, String paramTypeDisplay, Class<T> type) {
		if (paramValue == null)
			return null;
		if (type.equals(String.class))
			return type.cast(paramValue);
		
		try {
			try {
				Constructor<T> constructor = type.getConstructor(String.class);
				return constructor.newInstance(paramValue);
			} catch (NoSuchMethodException nsme) {
				Method method = type.getDeclaredMethod("valueOf", String.class);
				@SuppressWarnings("unchecked")
				T t = (T) method.invoke(null, paramValue);
				return t;
			}
		} catch (InvocationTargetException ite) {
			if (ite.getTargetException() instanceof NumberFormatException) {
				throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The `" + paramName + "` " + paramTypeDisplay + " '" + paramValue + "' must be a number");
			} else {
				throw new WebScriptException(HttpStatus.INTERNAL_SERVER_ERROR.value(), "An unexpected issue occurred", ite);
			}
		} catch (NoSuchMethodException | IllegalAccessException | InstantiationException e) {
			throw new WebScriptException(HttpStatus.INTERNAL_SERVER_ERROR.value(), "An unexpected issue occurred", e);
		}
	}
    
}
