package com.rcpky.generics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;

public final class CollectionUtils {

    private CollectionUtils() {
        // Utility class
    }

    public static <T> T find(
            List<T> items,
            Predicate<T> predicate) {

        for (T item : items) {
            if (predicate.test(item)) {
                return item;
            }
        }

        return null;
    }

    public static <T> List<T> filter(
            List<T> items,
            Predicate<T> predicate) {

        List<T> result = new ArrayList<>();

        for (T item : items) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }

        return result;
    }

    public static <T, R> List<R> map(
            List<T> items,
            Function<T, R> mapper) {

        List<R> result = new ArrayList<>();

        for (T item : items) {
            result.add(mapper.apply(item));
        }

        return result;
    }

    // Integer -> Number
    //Why extends on source?
    // bcz we want to copy the elements from source to destination
    //Why super on destination?
    // bcz we want to copy the elements from source to destination
    //PECS - Producer Extends, Consumer Super
    public static <T> void copyOf(List<? extends T> source, List<? super T> destination){
        source.forEach(destination::add);
    }

    public static <T extends Comparable<? super T>> void sort(List<T> list){
        list.sort(Comparator.naturalOrder());
    }

    public static <T> void sort(List<T> list, Comparator<? super T> comparator){
        list.sort(comparator);
    }
}
