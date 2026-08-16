package com.rcpky.functionalProgramming.lambdaExpressions;

public class User{
    String name;
    Integer age;
    Integer salary;
    String address;
    public User(String name, int age,int salary, String address) {
        this.name = name;
        this.age = age;
        this.salary = salary;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getSalary() {
        return salary;
    }

    public String getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return this.name + " " + this.age + " " + this.salary + " " + this.address;
    }
}