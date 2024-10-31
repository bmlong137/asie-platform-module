package com.inteligr8.alfresco.asie.service;

import java.nio.charset.Charset;

import org.apache.commons.codec.digest.MurmurHash3;
import org.springframework.stereotype.Component;

@Component
public class SolrShardHashService {
	
	private final Charset charset = Charset.forName("utf-8");
	
	public int hash(Object obj, int shardCount) {
		String str = obj.toString();
		byte[] bytes = str.getBytes(this.charset);
		
		// From ASIE source:
		// Math.abs(Hash.murmurhash3_x86_32(shardBy, 0, shardBy.length(), 66)) % shardCount
		
		// Using Apache Commons Codec:
		MurmurHash3.IncrementalHash32x86 hash = new MurmurHash3.IncrementalHash32x86();
		hash.start(66);
		hash.add(bytes, 0, bytes.length);
		return Math.abs(hash.end()) % shardCount;
	}

}
