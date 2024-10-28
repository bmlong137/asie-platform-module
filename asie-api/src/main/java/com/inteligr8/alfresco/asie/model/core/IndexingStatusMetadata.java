package com.inteligr8.alfresco.asie.model.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.inteligr8.solr.model.ResponseAction;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IndexingStatusMetadata extends ResponseAction {
	
	@JsonProperty(value = "ACL", access = Access.READ_ONLY)
	private Boolean aclIndexed;
	
	@JsonProperty(value = "CONTENT", access = Access.READ_ONLY)
	private Boolean contentIndexed;
	
	@JsonProperty(value = "METADATA", access = Access.READ_ONLY)
	private Boolean metadataIndexed;
	
	public boolean isAclIndexed() {
		return Boolean.TRUE.equals(this.aclIndexed);
	}
	
	public Boolean getAclIndexed() {
		return aclIndexed;
	}
	
	protected void setAclIndexed(Boolean aclIndexed) {
		this.aclIndexed = aclIndexed;
	}
	
	public boolean isContentIndexed() {
		return Boolean.TRUE.equals(this.contentIndexed);
	}
	
	public Boolean getContentIndexed() {
		return contentIndexed;
	}
	
	protected void setContentIndexed(Boolean contentIndexed) {
		this.contentIndexed = contentIndexed;
	}
	
	public boolean isMetadataIndexed() {
		return Boolean.TRUE.equals(this.metadataIndexed);
	}
	
	public Boolean getMetadataIndexed() {
		return metadataIndexed;
	}
	
	protected void setMetadataIndexed(Boolean metadataIndexed) {
		this.metadataIndexed = metadataIndexed;
	}

}
