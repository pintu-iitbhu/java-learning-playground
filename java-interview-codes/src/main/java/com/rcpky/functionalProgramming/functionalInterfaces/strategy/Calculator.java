package com.rcpky.functionalProgramming.functionalInterfaces.strategy;

import java.util.function.BinaryOperator;

public class Calculator {

    static int add(Integer a, Integer b){
        return a + b;
    }

    static  int sub(int a, int b){
        return a - b;
    }

    static  int mul(int a, int b){
        return a * b;
    }

    static  int div(int a, int b){
        return a / b;
    }

    static int calculate(int a, int b, CustomOperation operation){
        return operation.apply(a, b);
    }

    static int calculate(int a, int b, BinaryOperator<Integer> operation){
        return operation.apply(a, b);
    }

    static int calculateV2(int a, int b, BinaryOperator<Integer> operation){
        return operation.apply(a, b);
    }

    public  static void main(String[] args) {

        CustomOperation add = (a, b) -> a + b;
        CustomOperation subtract = (a, b) -> a - b;
        CustomOperation multiply = (a, b) -> a * b;
        CustomOperation divide = (a, b) -> a / b;

        System.out.println(calculate(40, 20, add));
        System.out.println(calculate(40, 20, subtract));
        System.out.println(calculate(40, 20, multiply));
        System.out.println(calculate(40, 20, divide));


        BinaryOperator<Integer> binaryOperatorAdd = (a, b) -> a + b;
        BinaryOperator<Integer> binaryOperatorSubtract = (a, b) -> a - b;
        BinaryOperator<Integer> binaryOperatorMultiply = (a, b) -> a * b;
        BinaryOperator<Integer> binaryOperatorDivide = (a, b) -> a / b;

        System.out.println(calculate(40, 20, binaryOperatorAdd));
        System.out.println(calculate(40, 20, binaryOperatorSubtract));
        System.out.println(calculate(40, 20, binaryOperatorMultiply));
        System.out.println(calculate(40, 20, binaryOperatorDivide));

        System.out.println(
                calculateV2(10, 5, (a, b) -> a * b)
        );

        // method reference
        System.out.println(calculateV2(40, 20, Calculator::add));
        System.out.println(calculateV2(40, 20, Calculator::sub));
        System.out.println(calculateV2(40, 20, Calculator::mul));
        System.out.println(calculateV2(40, 20, Calculator::div));

    }
}
