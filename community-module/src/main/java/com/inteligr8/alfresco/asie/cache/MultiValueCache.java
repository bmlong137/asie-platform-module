package com.inteligr8.alfresco.asie.cache;

import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;

import org.alfresco.repo.cache.SimpleCache;

public class MultiValueCache<K extends Serializable, V, C extends Collection<V>> implements SimpleCache<K, C> {
	
	private SimpleCache<K, C> cache;
	private Class<?> collectionType;
	
	public MultiValueCache(SimpleCache<K, C> cache, Class<?> collectionType) {
		this.cache = cache;
		this.collectionType = collectionType;
	}
	
	@SuppressWarnings("unchecked")
	public boolean add(K key, V value) {
		C c = this.cache.get(key);
		if (c != null)
			return c.add(value);
		
		try {
			Constructor<?> constructor = this.collectionType.getConstructor();
			c = (C) constructor.newInstance();
			this.cache.put(key, c);
			return c.add(value);
		} catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException | InstantiationException e) {
			throw new UnsupportedOperationException(e.getMessage(), e);
		}
	}
	
	@Override
	public void clear() {
		this.cache.clear();
	}
	
	@Override
	public C get(K key) {
		return this.cache.get(key);
	}
	
	@Override
	public boolean contains(K key) {
		C c = this.cache.get(key);
		return c == null ? false : !c.isEmpty();
	}
	
	@Override
	public Collection<K> getKeys() {
		return this.cache.getKeys();
	}
	
	@Override
	public void put(K key, C value) {
		this.cache.put(key, value);
	}
	
	@Override
	public void remove(K key) {
		this.cache.remove(key);
	}

}
