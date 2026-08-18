package com.rcpky.generics.inmemorycache;

public interface EvictionPolicy<K> {
    void recordAccess(K key);

    void recordRemoval(K key);

    // Returns the key that needs to be evicted, or null if empty
    K chooseEvictionCandidate();
}
