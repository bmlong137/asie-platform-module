package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardState;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class ShardSet implements Serializable {
	
	private static final long serialVersionUID = -8891094367429601316L;

	/**
	 * Examples:
	 * 
	 * MOD_ACL_ID
	 * ACL_ID
	 * DB_ID
	 * DB_ID_RANGE;range:0-20000
	 * DATE;key:cm:created
	 * DATE;key:cm:created;date.grouping:3
	 * PROPERTY;key:cm:created;regex:^d{4}
	 */
	private static final Pattern shardSetPattern = Pattern.compile("([A-Z]+)(;fulltext)?(;([a-z]+):([^;]+))?(;([a-z]+):([^;]+))?");
	
	private final ShardMethodEnum method;
	private final boolean hasContent;
	private final Map<String, String> config;
	private transient Integer hash;
	
	public ShardSet(Floc floc, ShardState anyShardNode) {
		this.method = floc.getShardMethod();
		this.hasContent = floc.hasContent();
		this.config = (floc.getPropertyBag().isEmpty() && anyShardNode != null) ? anyShardNode.getPropertyBag() : floc.getPropertyBag(); 
	}
	
	public ShardSet(String shardSetSpec) {
    	Matcher matcher = shardSetPattern.matcher(shardSetSpec);
    	if (!matcher.find())
    		throw new IllegalArgumentException("The shard set '" + shardSetSpec + "' is not properly formatted");
    	
    	this.method = ShardMethodEnum.valueOf(matcher.group(1));
    	this.hasContent = ";fulltext".equals(matcher.group(2));
    	this.config = new HashMap<>();
    	for (int g = 3; g < matcher.groupCount(); g += 3)
    		if (matcher.group(g) != null)
    			this.config.put("shard." + matcher.group(g+1), matcher.group(g+2));
	}
	
	public ShardMethodEnum getMethod() {
		return method;
	}
	
	public boolean hasContent() {
		return hasContent;
	}
	
	public String toSpec() {
		StringBuilder spec = new StringBuilder(this.method.toString());
		if (this.hasContent)
			spec.append(";fulltext");
		for (Entry<String, String> c : this.config.entrySet()) {
			if (!c.getKey().startsWith("shard."))
				continue;
			spec.append(';').append(c.getKey().substring(6)).append(':').append(c.getValue());
		}
		return spec.toString();
	}
	
	public Map<String, String> getConfig() {
		return config;
	}
	
	public boolean isFor(ShardState shardState) {
		return this.method.equals(shardState.getShardInstance().getShard().getFloc().getShardMethod()) &&
				this.hasContent == shardState.getShardInstance().getShard().getFloc().hasContent() &&
				this.isConfigurationFor(shardState.getPropertyBag());
	}
	
	public boolean isConfigurationFor(Map<String, String> propertyBag) {
		for (Entry<String, String> config : this.config.entrySet()) {
			if (config.getValue() == null || !config.getValue().equals(propertyBag.get(config.getKey())))
				return false;
		}
		
		return true;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof ShardSet))
			return false;
		
		ShardSet shardSet = (ShardSet) obj;
		return this.method.equals(shardSet.method) && this.config.equals(shardSet.config);
	}
	
	@Override
	public int hashCode() {
		if (this.hash == null) {
			this.hash = new HashCodeBuilder().append(this.method).append(this.hasContent).append(this.config).build();
		}
		
		return this.hash;
	}
	
	@Override
	public String toString() {
		return this.toSpec();
	}

}
