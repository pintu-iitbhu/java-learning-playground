package com.rcpky.generics.inmemorycache;

import java.util.HashMap;

public class InMemoryCache<K,V> implements Cache<K,V>{

    private HashMap<K,V> cache;
    private int capacity;
    private EvictionPolicy<K> evictionPolicy;

    public  InMemoryCache(int capacity, EvictionPolicy<K> evictionPolicy) {
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        this.cache = new HashMap<>();
    }

    @Override
    public void put(K key, V value) {
        cache.put(key, value);
        evictionPolicy.recordAccess(key);
        if (cache.size() > capacity) {
            K evictedKey = evictionPolicy.chooseEvictionCandidate();
            if (evictedKey != null) {
                cache.remove(evictedKey);
                evictionPolicy.recordRemoval(evictedKey);
            }
        }
    }

    @Override
    public V get(K key) {
        if (cache.containsKey(key)) {
            evictionPolicy.recordAccess(key);
            return cache.get(key);
        }
        return null;
    }

    @Override
    public void remove(K key) {

        if (cache.containsKey(key)) {
            cache.remove(key);
            evictionPolicy.recordRemoval(key);
        }
    }

    @Override
    public void clear() {

    }

    @Override
    public int size() {
        return this.cache.size();
    }
}
