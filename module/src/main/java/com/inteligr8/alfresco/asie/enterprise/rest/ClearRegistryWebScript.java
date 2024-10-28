package com.inteligr8.alfresco.asie.enterprise.rest;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.extensions.webscripts.AbstractWebScript;
import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.extensions.webscripts.WebScriptResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.enterprise.service.ShardBackupService;
import com.inteligr8.alfresco.asie.enterprise.service.ShardStateService;

@Component(value = "webscript.com.inteligr8.alfresco.asie.enterprise.registry.delete")
public class ClearRegistryWebScript extends AbstractWebScript {
	
	@Autowired
	private ShardBackupService sbs;
	
	@Autowired
	private ShardStateService sss;

    @Override
    public void execute(WebScriptRequest req, WebScriptResponse res) throws IOException {
    	this.sss.clear();
    	this.sbs.forget();

    	res.setStatus(HttpStatus.OK.value());
    }
    
}
