package com.inteligr8.alfresco.asie.spi;

import java.util.Map;
import java.util.Set;

import com.inteligr8.alfresco.asie.model.ShardInstance;

public interface ReconcileCallback {
	
	void reconciled(long nodeDbId);
	
	void unreconciled(long nodeDbId);
	
	void processed(long nodeDbId,
			Set<ShardInstance> instsReconciled,
			Set<ShardInstance> instsReconciling,
			Map<ShardInstance, String> instsErrorMessages);

}
