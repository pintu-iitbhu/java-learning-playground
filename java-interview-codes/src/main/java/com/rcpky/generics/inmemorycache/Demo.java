package com.rcpky.generics.inmemorycache;

public class Demo {
    public static void main(String[] args) {
        LRUEvictionPolicy<String> evictionPolicy = new LRUEvictionPolicy<>(3);
        InMemoryCache<String, String> cache = new InMemoryCache<>(3, evictionPolicy);
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        cache.put("key4", "value4");
        System.out.println(cache.get("key1"));
        System.out.println(cache.get("key2"));
        System.out.println(cache.get("key3"));
        System.out.println(cache.get("key4"));

    }
}
