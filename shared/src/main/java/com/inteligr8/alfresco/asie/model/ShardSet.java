package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import org.alfresco.repo.index.shard.Floc;
import org.alfresco.repo.index.shard.ShardMethodEnum;
import org.alfresco.repo.index.shard.ShardState;
import org.alfresco.service.cmr.repository.StoreRef;
import org.alfresco.util.collections.CollectionUtils;
import org.apache.commons.collections4.map.CompositeMap;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import com.inteligr8.alfresco.asie.SimpleCaster;

public class ShardSet implements Serializable {
	
	private static final long serialVersionUID = -8891094367429601316L;
	private static final String DEFAULT_SOLR_TEMPLATE = "rerank";
	
	public static ShardSet from(Floc floc, ShardState anyShardState) {
		return new ShardSet(floc, anyShardState);
	}
	
	public static ShardSet from(String coreName, String spec) {
		return new ShardSet(coreName, spec);
	}

	private final String core;
	private final ShardMethodEnum method;
	private final boolean hasContent;
	private final String template;
	private final Set<StoreRef> storeRefs;
	private final Short shards;
	private final Pair<Long, Long> range;
	private final Byte dateGrouping;
	private final String prefixedProperty;
	private final Pattern regex;
	private transient String spec;
	
	private ShardSet(Floc floc, ShardState anyShardNode) {
		String shardCoreName = anyShardNode.getPropertyBag().get("coreName");
		int lastDash = shardCoreName.lastIndexOf('-');
		this.core = shardCoreName.substring(0, lastDash);
		
		this.method = floc.getShardMethod();
		this.hasContent = floc.hasContent();
		this.template = floc.getTemplate();
		this.storeRefs = floc.getStoreRefs();
		CompositeMap<String, String> propbag = new CompositeMap<>(floc.getPropertyBag(), anyShardNode.getPropertyBag());

		Short shards = null;
		Pair<Long, Long> range = null;
		Byte dateGrouping = null;
		String prefixedProperty = null;
		String regex = null;
		
		switch (this.method) {
			case DB_ID_RANGE:
				range = this.strToRange(propbag.get("shard.range"));
				break;
			case DATE:
				dateGrouping = SimpleCaster.transform(propbag.get("shard.date.grouping"), Byte.class);
			case PROPERTY:
			case EXPLICIT_ID:
				prefixedProperty = StringUtils.trimToNull(propbag.get("shard.key"));
				regex = StringUtils.trimToNull(propbag.get("shard.regex"));
			default:
				shards = (short) floc.getNumberOfShards();
		}
		
		this.range = range;
		this.shards = shards;
		this.dateGrouping = dateGrouping;
		this.prefixedProperty = prefixedProperty;
		this.regex = regex == null ? null : Pattern.compile(regex);
	}
	
	public Floc toAlfrescoModel() {
		Floc floc = new Floc();
		floc.setShardMethod(this.method);
		floc.setHasContent(this.hasContent);
		floc.setTemplate(this.template);
		floc.setStoreRefs(new HashSet<>(this.storeRefs));
		floc.getPropertyBag().put("coreName", this.core);
		
		switch (this.method) {
			case DB_ID_RANGE:
				floc.getPropertyBag().put("shard.range", this.range.getLeft() + "-" + this.range.getRight());
				break;
			case DATE:
				if (this.dateGrouping != null)
					floc.getPropertyBag().put("shard.date.grouping", this.dateGrouping.toString());
			case PROPERTY:
			case EXPLICIT_ID:
				floc.getPropertyBag().put("shard.key", this.prefixedProperty);
				if (this.regex != null)
					floc.getPropertyBag().put("shard.regex", this.regex.pattern());
			default:
				if (this.shards != null)
					floc.setNumberOfShards(this.shards.intValue());
		}
		
		return floc;
	}
	
	private ShardSet(String coreName, String shardSetSpec) {
		String[] parts = shardSetSpec.split("[;|_]");
		if (parts.length == 0)
			throw new IllegalArgumentException();
		
		this.core = coreName;
		this.method = ShardMethodEnum.valueOf(parts[0].toUpperCase());
		
		boolean hasContent = false;
		String template = DEFAULT_SOLR_TEMPLATE;
		StoreRef storeRef = StoreRef.STORE_REF_WORKSPACE_SPACESSTORE;
		Pair<Long, Long> range = null;
		Short shards = null;
		Byte dateGrouping = null;
		String prefixedProperty = null;
		String regex = null;
		
		for (int i = 1; i < parts.length; i++) {
			int colon = parts[i].indexOf(":");
			String fieldName = colon < 0 ? parts[i] : parts[i].substring(0, colon);
			String fieldValue = colon < 0 ? null : parts[i].substring(colon+1);
			
			switch (fieldName) {
				case "txt":
				case "text":
				case "fulltext":
				case "content":
				case "hasContent":
				case "hasText":
					hasContent = true;
					break;
				case "t":
				case "template":
					template = fieldValue;
					break;
				case "sref":
				case "storeRef":
					storeRef = new StoreRef(fieldValue);
					break;
				case "s":
				case "shards":
					shards = SimpleCaster.transform(fieldValue, Short.class);
					break;
				case "range":
					range = this.strToRange(fieldValue);
					break;
				case "date.grouping":
					dateGrouping = SimpleCaster.transform(fieldValue, Byte.class);
					break;
				case "k":
				case "key":
					prefixedProperty = fieldValue;
					break;
				case "regex":
					regex = fieldValue;
					break;
				default:
					throw new IllegalArgumentException();
			}
		}
		
		this.hasContent = hasContent;
		this.template = template;
		this.storeRefs = CollectionUtils.asSet(storeRef);
		this.shards = shards;
		this.range = range;
		this.dateGrouping = dateGrouping;
		this.prefixedProperty = prefixedProperty;
		this.regex = regex == null ? null : Pattern.compile(regex);
	}
	
	private Pair<Long, Long> strToRange(String str) {
		str = StringUtils.trimToNull(str);
		if (str == null)
			return null;
		
		String[] rangeValues = str.split("-");
		return Pair.of(Long.valueOf(rangeValues[0]), Long.valueOf(rangeValues[1]));
	}
	
	public String getCore() {
		return core;
	}
	
	public ShardMethodEnum getMethod() {
		return method;
	}
	
	public boolean hasContent() {
		return hasContent;
	}
	
	public String getTemplate() {
		return template;
	}
	
	public Set<StoreRef> getStoreRefs() {
		return storeRefs;
	}
	
	public Short getShards() {
		return shards;
	}
	
	public Pair<Long, Long> getRange() {
		return range;
	}
	
	public Byte getDateGrouping() {
		return dateGrouping;
	}
	
	public String getPrefixedProperty() {
		return prefixedProperty;
	}
	
	public Pattern getRegex() {
		return regex;
	}
	
	public String toSpec() {
		if (this.spec == null) {
			StringBuilder spec = new StringBuilder(this.method.toString());
			if (this.hasContent)
				spec.append(";txt");
			spec.append(";t:").append(this.template);
			spec.append(";sref:").append(StringUtils.join(this.storeRefs, ','));
			if (this.shards != null)
				spec.append(";s:").append(this.shards);
			if (this.range != null)
				spec.append(";range:").append(this.range.getLeft()).append('-').append(this.range.getRight());
			if (this.dateGrouping != null)
				spec.append(";date.grouping:").append(this.dateGrouping);
			if (this.prefixedProperty != null)
				spec.append(";k:").append(this.prefixedProperty);
			if (this.regex != null)
				spec.append(";regex:").append(this.regex);
			this.spec = spec.toString();
		}
		
		return spec;
	}
	
	public boolean contains(ShardState shardState) {
		Floc floc = shardState.getShardInstance().getShard().getFloc();
		CompositeMap<String, String> propbag = new CompositeMap<>(shardState.getPropertyBag(), floc.getPropertyBag());
		
		return this.method.equals(floc.getShardMethod()) &&
				this.hasContent == floc.hasContent() &&
				StringUtils.equals(this.template, floc.getTemplate()) &&
				this.storeRefs.equals(floc.getStoreRefs()) &&
				this.equals(this.shards, floc.getNumberOfShards()) &&
				this.equals(this.range, this.strToRange(propbag.get("shard.range"))) &&
				this.equals(this.dateGrouping, propbag.get("shard.date.grouping")) &&
				StringUtils.equals(this.prefixedProperty, propbag.get("shard.key")) &&
				this.equals(this.regex, propbag.get("shard.regex"));
	}
	
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof ShardSet))
			return false;
		
		ShardSet shardSet = (ShardSet) obj;
		return this.core.equals(shardSet.core);
	}
	
	private <T> boolean equals(Pattern p1, String s2) {
		s2 = StringUtils.trimToNull(s2);
		if (p1 == null) {
			return s2 == null;
		} else {
			return p1.pattern().equals(s2);
		}
	}
	
	private <T> boolean equals(T t1, T t2) {
		if (t1 == null) {
			return t2 == null;
		} else {
			return t1.equals(t2);
		}
	}
	
	@Override
	public int hashCode() {
		return this.core.hashCode();
	}
	
	@Override
	public String toString() {
		return this.core;
	}

}
