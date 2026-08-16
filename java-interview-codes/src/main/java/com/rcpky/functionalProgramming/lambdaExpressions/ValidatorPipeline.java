package com.rcpky.functionalProgramming.lambdaExpressions;

import java.util.function.Predicate;

public class ValidatorPipeline {

//    Create validators:
//
//    notNull
//    notEmpty
//    minimumLength
//    containsNumber
//
//    Combine them into a validation pipeline.

    // What if i have to throw exception if validation fails?



    public  static void main(String[] args) {


        Predicate<String> notNull = s -> s != null;
        Predicate<String> notEmpty = s -> !s.isEmpty();
        Predicate<String> minimumLength = s -> s.length() >= 5;
        Predicate<String> containsNumber = s -> s.matches(".*\\d.*");

        Predicate<String> notNullAndNotEmpty = notNull.and(notEmpty);
        Predicate<String> minimumLengthAndContainsNumber = minimumLength.and(containsNumber);


        Predicate<String> allValidators = notNull.and(notEmpty).and(minimumLength).and(containsNumber);

        if (allValidators.test("a")) {
            System.out.println("Valid");
        } else {
            System.out.println("Invalid");
        }



        System.out.println(notNull.test(null));
        System.out.println(allValidators.test(null));





    }
}
