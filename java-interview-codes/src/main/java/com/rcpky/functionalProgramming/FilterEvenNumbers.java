package com.rcpky.functionalProgramming;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class FilterEvenNumbers {

    public List<Integer> returnEvenNumbers(List<Integer> list){


        /// Iterative way
        List<Integer> list2 = new ArrayList<>();
        for (Integer integer : list) {
            if (integer % 2 == 0){
              list2.add(integer);
            }
        }
        return list2;
    }

    public List<Integer> returnEvenNumbersUsingStream(List<Integer> list){

        return list.stream()
                .filter(n -> n%2==0)
                .collect(Collectors.toList());

    }

    public List<Integer> returnEvenNumbersUsingLambdaFunction(List<Integer> list){

//        list.removeIf(n -> n%2 !=0);
//        return list;

        List<Integer> list2 = new ArrayList<>();
        list.forEach(n -> {
            if (n%2==0){
                list2.add(n);
            }
        });
        return  list2;
    }

    public List<Integer> squreOfNumbers(List<Integer> list){

        return list.stream()
                .map(n -> n*n)
                .collect(Collectors.toList());

    }

    public static String toUpperCase(String s){
        return s.toUpperCase();
    }

    public List<String> toUpperCase(List<String> list){

        return  list.stream()
                .map(FilterEvenNumbers::toUpperCase)
                .collect(Collectors.toList());
    }

    public  Integer calculateSum(List<Integer> list){

//        int sum=0;
//        for (Integer integer : list) {
//            sum = sum + integer;
//        }
//        return sum;

        return  list.stream()
                .reduce(0, Math::addExact);


    }



}
