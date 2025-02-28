package com.inteligr8.alfresco.asie;

import java.net.URL;

import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.rs.ClientJerseyImpl;

public class AsieClient extends ClientJerseyImpl {
	
	public AsieClient(String hostname) {
		super(new AsieClientConfiguration().withHostname(hostname));
		this.register();
	}
	
	public AsieClient(URL baseUrl) {
		super(new AsieClientConfiguration().withBaseUrl(baseUrl.toString()));
		this.register();
	}
	
	public CoreAdminApi getCoreAdminApi() {
		return this.getApi(this.getConfig().createAuthorizationFilter(), CoreAdminApi.class);
	}

}
