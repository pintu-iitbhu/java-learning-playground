package com.rcpky.generics.inmemorycache;

public class DLL<K> {
    public DLLNode<K> head;
    public DLLNode<K> tail;

    public DLL() {
        this.head = null;
        this.tail = null;
    }

    public DLLNode<K> add(K key) {
        DLLNode<K> node = new DLLNode<>(key);
        if (head == null) {
            head = node;
            tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        return node;
    }

    public void removeFromTail() {
        if (tail == null) {
            return;
        }
        DLLNode<K> temp = tail;
        tail = tail.prev;
        if (tail != null) {
            tail.next = null;
        } else {
            head = null;
        }
        temp.prev = null;
    }

    public void removeNode(DLLNode<K> node) {
        if (node == null) return;
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next;
        }
        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev;
        }
        node.prev = null;
        node.next = null;
    }

    public  DLLNode<K> getHead() {
        return head;
    }

    public DLLNode<K> getTail() {
        return tail;
    }

    public void moveDllNodeToHead(DLLNode<K> node) {
        if (node == null || node == head) {
            return;
        }
        if (node.prev != null) {
            node.prev.next = node.next;
        }
        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev;
        }
        node.next = head;
        node.prev = null;
        head.prev = node;
        head = node;
    }
}
