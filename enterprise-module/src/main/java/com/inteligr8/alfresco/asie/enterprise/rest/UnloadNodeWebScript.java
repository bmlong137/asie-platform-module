package com.inteligr8.alfresco.asie.enterprise.rest;

import org.springframework.extensions.webscripts.WebScriptRequest;
import org.springframework.stereotype.Component;

import com.inteligr8.alfresco.asie.rest.model.NodeParameterSet;

@Component(value = "webscript.com.inteligr8.alfresco.asie.node.delete")
public class UnloadNodeWebScript extends AbstractUnregisterNodeWebScript<NodeParameterSet> {
	
	@Override
	protected NodeParameterSet createParameters(WebScriptRequest req, String nodeHostname, int nodePort) {
		return new NodeParameterSet(nodeHostname, nodePort);
	}
    
}
