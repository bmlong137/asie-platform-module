package com.inteligr8.alfresco.asie.rest.model;

import com.inteligr8.alfresco.asie.model.ShardSet;

public class ShardParameterSet implements RequestParameterSet {
	
	private ShardSet set;
	private int id;
	
	public ShardParameterSet(ShardSet set, int id) {
		this.set = set;
		this.id = id;
	}
	
	public ShardSet getSet() {
		return set;
	}
	
	public int getId() {
		return id;
	}

}
