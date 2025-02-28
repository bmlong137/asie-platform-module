package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inteligr8.solr.model.Action;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IndexingStatusAction extends Action {
	
	@JsonProperty(value = "ACL")
	private Boolean aclIndexed;
	
	@JsonProperty(value = "CONTENT")
	private Boolean contentIndexed;
	
	@JsonProperty(value = "METADATA")
	private Boolean metadataIndexed;
	
	public boolean isAclIndexed() {
		return Boolean.TRUE.equals(this.aclIndexed);
	}
	
	public Boolean getAclIndexed() {
		return aclIndexed;
	}
	
	public boolean isContentIndexed() {
		return Boolean.TRUE.equals(this.contentIndexed);
	}
	
	public Boolean getContentIndexed() {
		return contentIndexed;
	}
	
	public boolean isMetadataIndexed() {
		return Boolean.TRUE.equals(this.metadataIndexed);
	}
	
	public Boolean getMetadataIndexed() {
		return metadataIndexed;
	}

}
