package com.inteligr8.alfresco.asie.model;

import java.io.Serializable;

public class PersistedNode implements Serializable {
		
    private static final long serialVersionUID = 4105196543023419818L;
    
    private final SolrHost node;
    private final long persistMillis;
    private long expireTimeMillis;
    
    public PersistedNode(SolrHost node, int persistMinutes) {
        this.node = node;
        this.persistMillis = persistMinutes * 60L * 1000L;
        this.reset();
    }
    
    public void reset() {
        this.expireTimeMillis = System.currentTimeMillis() + this.persistMillis;
    }
    
    public boolean isExpired() {
        return this.expireTimeMillis < System.currentTimeMillis();
    }
    
    public SolrHost getNode() {
        return this.node;
    }
    
    @Override
    public String toString() {
        return "node: " + this.node + "; expires in: " + (System.currentTimeMillis() - this.expireTimeMillis) + " ms";
    }
    
}
