package com.inteligr8.alfresco.asie.enterprise.rest;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.temporal.WeekFields;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.alfresco.repo.index.shard.ShardInstance;
import org.alfresco.repo.index.shard.ShardRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.extensions.webscripts.WebScriptException;
import org.springframework.http.HttpStatus;

import com.inteligr8.alfresco.asie.Constants;
import com.inteligr8.alfresco.asie.api.CoreAdminApi;
import com.inteligr8.alfresco.asie.compute.SolrShardEnumeratedHashTable;
import com.inteligr8.alfresco.asie.compute.SolrShardHashTable;
import com.inteligr8.alfresco.asie.compute.SolrShardNumericHashTable;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardInfo;
import com.inteligr8.alfresco.asie.enterprise.rest.model.ShardSetInfo;
import com.inteligr8.alfresco.asie.rest.AbstractAsieWebScript;
import com.inteligr8.alfresco.asie.service.SolrShardHashService;

public abstract class AbstractAsieEnterpriseWebScript extends AbstractAsieWebScript {
	
	private final Pattern sampleTypePattern = Pattern.compile("([A-Za-z]+)([0-9]+)");
	
	public enum SolrShardHashSampleType {
		PropertyYear,
		PropertyQuarter,
		PropertyMonth,
		PropertyWeek
	}
    
    @Autowired
    @Qualifier(Constants.BEAN_SHARD_REGISTRY)
    private ShardRegistry shardRegistry;
    
    @Autowired
    private SolrShardHashService sshs;
    
    protected ShardRegistry getShardRegistry() {
		return shardRegistry;
	}
    
    protected SolrShardHashTable<?> createSampleHashTable(String sampleType) {
    	Matcher matcher = this.sampleTypePattern.matcher(sampleType);
    	if (!matcher.find())
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The 'sampleType` is not properly formatted");
    	
    	try {
	    	SolrShardHashSampleType type = SolrShardHashSampleType.valueOf(matcher.group(1));
	    	int shards = Integer.parseInt(matcher.group(2));
	    	return this.createSampleHashTable(type, shards);
    	} catch (NumberFormatException nfe) {
    		// this should never happen, because of the regex
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The 'sampleType` number '" + matcher.group(2) + "' is not properly formatted");
    	} catch (IllegalArgumentException iae) {
    		throw new WebScriptException(HttpStatus.BAD_REQUEST.value(), "The 'sampleType` '" + matcher.group(1) + "' is not supported");
    	}
	}
    
    protected SolrShardHashTable<?> createSampleHashTable(SolrShardHashSampleType sampleType, int shards) {
		int thisYear = Year.now().getValue();
		
    	switch (sampleType) {
    		case PropertyYear:
    			return new SolrShardNumericHashTable(shards, this.sshs).build(thisYear-40, thisYear+10);
    		case PropertyQuarter:
    			List<String> quarters = new LinkedList<>();
    			for (int year = thisYear - 15; year <= thisYear + 5; year++)
    				for (int quarter = 1; quarter <= 4; quarter++)
    					quarters.add(year + "-Q" + quarter);
    			return new SolrShardEnumeratedHashTable(shards, this.sshs).build(quarters);
    		case PropertyMonth:
    			NumberFormat monthFormat = NumberFormat.getInstance();
    			monthFormat.setMinimumIntegerDigits(2);
    			
    			List<String> months = new LinkedList<>();
    			for (int year = thisYear - 15; year <= thisYear + 5; year++)
    				for (Month month : Month.values())
    					months.add(year + "-" + monthFormat.format(month.getValue()));
    			return new SolrShardEnumeratedHashTable(shards, this.sshs).build(months);
    		case PropertyWeek:
    			List<String> weeks = new LinkedList<>();
    			for (int year = thisYear - 15; year <= thisYear + 5; year++) {
    				int maxWeek = LocalDate.of(year, Month.DECEMBER.getValue(), 31).get(WeekFields.SUNDAY_START.weekOfYear());
    				for (int week = 1; week <= maxWeek; week++)
    					weeks.add(year + "-W" + week);
    			}
    			return new SolrShardEnumeratedHashTable(shards, this.sshs).build(weeks);
    		default:
    			throw new IllegalArgumentException();
    	}
    }
    
    protected void addShardHashSamples(ShardSetInfo shardSet, ShardInfo shard, SolrShardHashTable<?> sampleHashTable) {
    	Set<Object> existingValues = shardSet.getShardHashSamples().get(shard.getId());
    	if (existingValues == null) {
    		existingValues = new HashSet<>();
    		shardSet.getShardHashSamples().put(shard.getId(), existingValues);
    	}
    	
    	Set<?> values = sampleHashTable.hashReverse(shard.getId());
    	if (values != null)
    		existingValues.addAll(values);
	}
    
    protected void addShardHashSamples(ShardInfo shard, SolrShardHashTable<?> sampleHashTable) {
    	this.addShardHashSamples(shard.getShardSet(), shard, sampleHashTable);
    }
    
    protected int getLatestTxId() {
    	return 0;
    }
    
    protected CoreAdminApi getApi(ShardInstance shard) {
    	return this.createApi(shard.getHostName(), shard.getPort());
    }
    
}
