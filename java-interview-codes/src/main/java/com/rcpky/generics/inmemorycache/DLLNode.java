package com.rcpky.generics.inmemorycache;

public class DLLNode<K> {
    K key;
    DLLNode<K> prev;
    DLLNode<K> next;

    public DLLNode(K key) {
        this.key = key;
        this.prev = null;
        this.next = null;
    }
}
