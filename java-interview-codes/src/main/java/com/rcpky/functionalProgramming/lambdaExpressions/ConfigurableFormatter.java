package com.rcpky.functionalProgramming.lambdaExpressions;

import java.util.function.Function;

public class ConfigurableFormatter {

    //At first glance, notice that prefix is a parameter of createFormatter() but is not a parameter of the returned lambda.
    //The lambda uses it from the surrounding scope:
    //This is called a closure.
    // message -> prefix + ": " + message
    //           ↑
    //       captured variable
    static Function<String, String> format(String prefix){
        String normalizedPrefix = prefix.toUpperCase();
        return message ->
                normalizedPrefix + ": " + message;
    }

    static Function<Integer, Integer> mutiplier(final Integer a){
        return b -> a * b;
    }


    public static void main(String[] args) {

        Function<String, String> errorFormat = format("Error");
        Function<String, String> infoFormat = format("Info");

        System.out.println(errorFormat.apply("User not found"));
        System.out.println(infoFormat.apply("User found"));


        Function<Integer, Integer> mutiplier = mutiplier(10);

        System.out.println(mutiplier.apply(5));


    }
}
