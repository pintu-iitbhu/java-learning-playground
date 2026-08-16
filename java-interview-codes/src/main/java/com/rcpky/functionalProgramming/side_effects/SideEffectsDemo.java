package com.rcpky.functionalProgramming.side_effects;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SideEffectsDemo {

    public  static void main(String[] args) {

        List<Integer> numbers = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toList());

        List<Integer> result = new ArrayList<>();

        numbers.parallelStream()
                .filter(e -> e % 2 == 0)
                .forEach(result::add);


        System.out.println(result.size());
        //Above code looks fine but it has side effects
        //Side effects are not allowed in functional programming
        //Side effects are not allowed in lambda expressions
        //Side effects are not allowed in method references
        //ArrayList is not thread-safe.
        //parallelStream() processes elements concurrently using multiple threads.
        //forEach() is not thread-safe.
        // parallelStream()
        //       ↓
        //multiple threads
        //       ↓
        //shared mutable state
        //       ↓
        //side effect
        //       ↓
        //race condition

        //Correct Functional Solution

        List<Integer> result2 = numbers.stream()
                .filter(e -> e % 2 == 0)
                .collect(Collectors.toList());

        System.out.println(result2.size());


    }
}
