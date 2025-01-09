package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.alfresco.repo.security.authentication.AuthenticationUtil;
import org.alfresco.service.cmr.security.AuthorityService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.extensions.webscripts.Description.RequiredAuthentication;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;

import net.sf.acegisecurity.GrantedAuthority;

public abstract class AbstractWebScript extends org.springframework.extensions.webscripts.AbstractWebScript implements InitializingBean {
	
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@Value("${inteligr8.asie.allowedAuthorities}")
	private String authorizedAuthoritiesStr;
	
	@Autowired
	private AuthorityService authorityService;
	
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
		
		if (this.authorizedAuthorities.isEmpty()) {
			this.logger.warn("All authenticated users will be authorized to access web scripts");
		} else {
			this.logger.debug("Allowing only authorities: {}", this.authorizedAuthorities);
		}
	}
	
	protected Set<String> getAuthorities() {
		return this.authorizedAuthorities;
	}
	
	@Override
	public final void execute(WebScriptRequest request, WebScriptResponse response) throws IOException {
		if (RequiredAuthentication.user.equals(this.getDescription().getRequiredAuthentication())) {
			if (!this.isAuthorized())
				throw new WebScriptException(HttpStatus.FORBIDDEN.value(), "You are not authorized for access this resource.");
		}
		
		this.executeAuthorized(request, response);
	}
	
	protected boolean isAuthorized() {
		if (this.getAuthorities().contains(AuthenticationUtil.getFullyAuthenticatedUser()))
			return true;
		for (GrantedAuthority auth : AuthenticationUtil.getFullAuthentication().getAuthorities()) {
			if (this.getAuthorities().contains(auth.getAuthority()))
				return true;
		}
		
		Set<String> authorities = this.authorityService.getAuthoritiesForUser(AuthenticationUtil.getFullyAuthenticatedUser());
		if (authorities != null) {
			if (!Collections.disjoint(this.getAuthorities(), authorities))
				return true;
		}
		
		this.logger.trace("Not authorized: user '{}'; authorities: {} + {}", AuthenticationUtil.getFullyAuthenticatedUser(), AuthenticationUtil.getFullAuthentication().getAuthorities(), authorities);
		return false;
	}
	
	public abstract void executeAuthorized(WebScriptRequest request, WebScriptResponse response) throws IOException;
	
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
