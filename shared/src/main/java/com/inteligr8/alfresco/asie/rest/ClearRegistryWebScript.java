package com.inteligr8.alfresco.asie.rest;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.service.ShardBackupService;
import com.inteligr8.alfresco.asie.spi.ShardStateService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.registry.delete")
public class ClearRegistryWebScript extends AbstractWebScript {
	
	@Autowired
	private ShardBackupService sbs;
	
	@Autowired
	private ShardStateService sss;
	
	@Override
	public void executeAuthorized(WebScriptRequest request, WebScriptResponse response) throws IOException {
    	this.sss.clear();
    	this.sbs.forget();

    	response.setStatus(HttpStatus.OK.value());
    }
    
}
