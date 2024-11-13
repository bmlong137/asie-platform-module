package com.inteligr8.alfresco.asie.util;

import java.util.Comparator;

import org.alfresco.repo.index.shard.ShardMethodEnum;

import com.inteligr8.alfresco.asie.model.ShardSet;

public class ShardSetSearchComparator implements Comparator<ShardSet> {
	
	@Override
	public int compare(ShardSet ss1, ShardSet ss2) {
		int compare = this.compare(ss1.getMethod(), ss2.getMethod());
		if (compare != 0)
			return compare;
		
		return this.compare(ss1.getShards(), ss2.getShards());
	}
	
	private int compare(ShardMethodEnum method1, ShardMethodEnum method2) {
		if (method1.equals(method2))
			return 0;
		
		switch (method1) {
			case EXPLICIT_ID:
			case EXPLICIT_ID_FALLBACK_LRIS:
				return -1;
			case PROPERTY:
			case DATE:
				switch (method2) {
					case EXPLICIT_ID:
					case EXPLICIT_ID_FALLBACK_LRIS:
						return 1;
					default:
						return -1;
				}
			case ACL_ID:
			case MOD_ACL_ID:
				switch (method2) {
					case EXPLICIT_ID:
					case EXPLICIT_ID_FALLBACK_LRIS:
					case PROPERTY:
					case DATE:
						return 1;
					default:
						return -1;
				}
			default:
				switch (method2) {
					case EXPLICIT_ID:
					case EXPLICIT_ID_FALLBACK_LRIS:
					case PROPERTY:
					case DATE:
					case ACL_ID:
					case MOD_ACL_ID:
						return 1;
					default:
			}
		}
		
		return 0;
	}
	
	private int compare(Short shards1, Short shards2) {
		// the larger the shard count, the more shards that may need to be queried
		// so prefer smaller shard counts
		// no shard count (DB_ID_RANGE) should be treated as the worst (unlimited) 
		if (shards1 == null && shards2 == null) {
			return 0;
		} else if (shards1 == null) {
			return 1;
		} else if (shards2 == null) {
			return -1;
		} else {
			return shards1.compareTo(shards2);
		}
	}

}
