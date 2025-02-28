package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.alfresco.repo.index.shard.ShardInstance;

public class SolrHost implements Serializable {
	
	private static final long serialVersionUID = -8834744746109388928L;
	private static final Pattern PATTERN = Pattern.compile("([^:]+):([0-9]+)([^0-9]?.*)");
	
	public static SolrHost from(ShardInstance shardNode) {
		return new SolrHost(shardNode);
	}
	
	public static SolrHost from(String spec) {
		return new SolrHost(spec);
	}

	private final String spec;
	private final String hostname;
	private final int port;
	private final String path;
	
	protected SolrHost(ShardInstance shardNode) {
		this.hostname = shardNode.getHostName();
		this.port = shardNode.getPort();

		// baseUrl is to the shard; we want to the node, so exclude the core
		int lastSlash = shardNode.getBaseUrl().lastIndexOf('/');
		this.path = shardNode.getBaseUrl().substring(0, lastSlash);
		
		this.spec = this.hostname + ":" + this.port + this.path;
	}
	
	protected SolrHost(String spec) {
		this.spec = spec;
		
		Matcher matcher = PATTERN.matcher(spec);
		if (!matcher.find())
			throw new IllegalArgumentException();
		this.hostname = matcher.group(1);
		this.port = Integer.parseInt(matcher.group(2));
		this.path = matcher.group(3);
	}
	
	public String getSpec() {
		return this.spec;
	}
	
	public String getHostname() {
		return this.hostname;
	}
	
	public int getPort() {
		return this.port;
	}
	
	public String getPath() {
		return this.path;
	}
	
	public URL toUrl(String protocol) {
		try {
			return new URL(protocol + "://" + this.hostname + ':' + this.port + this.path);
		} catch (MalformedURLException mue) {
			throw new IllegalArgumentException(mue.getMessage());
		}
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof SolrHost))
			return false;
		
		SolrHost shardNode = (SolrHost) obj;
		return this.spec.equals(shardNode.spec);
	}
	
	@Override
	public int hashCode() {
		return this.spec.hashCode();
	}
	
	@Override
	public String toString() {
		return this.spec;
	}

}
