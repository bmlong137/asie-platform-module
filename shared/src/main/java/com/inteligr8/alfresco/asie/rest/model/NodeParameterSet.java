package com.inteligr8.alfresco.asie.rest.model;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class NodeParameterSet implements RequestParameterSet {
	
	private String hostname;
	private int port;
	
	public NodeParameterSet(String hostname, int port) {
		this.hostname = hostname;
		this.port = port;
	}
	
	public String getHostname() {
		return hostname;
	}
	
	public int getPort() {
		return port;
	}
	
	public InetAddress getAddress() {
		try {
			return InetAddress.getByName(this.hostname);
		} catch (UnknownHostException uhe) {
			// suppress
			return null;
		}
	}

}
