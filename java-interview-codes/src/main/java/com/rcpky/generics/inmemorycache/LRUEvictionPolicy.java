package com.rcpky.generics.inmemorycache;

import java.util.HashMap;

public class LRUEvictionPolicy<K> implements EvictionPolicy<K>{
    private DLL<K> dll;
    private HashMap<K,DLLNode<K>> map;
    private int capacity;

    public LRUEvictionPolicy(int capacity) {
        this.capacity = capacity;
        this.dll = new DLL<>();
        this.map = new HashMap<>();
    }
    @Override
    public void recordAccess(K key) {
        if (map.containsKey(key)) {
            DLLNode<K> node = map.get(key);
            dll.moveDllNodeToHead(node);
        } else {
            DLLNode<K> node = dll.add(key);
            map.put(key, node);
        }
    }

    @Override
    public void recordRemoval(K key) {
        DLLNode<K> node = map.remove(key);
        if (node != null) {
            dll.removeNode(node);
        }
    }

    @Override
    public K chooseEvictionCandidate() {
        DLLNode<K> tail = dll.getTail();
        return tail.key;
    }
}
