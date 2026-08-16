package com.rcpky.functionalProgramming.functionalInterfaces.custom_supplier;

public class User {
    private  String name;
    private   int age;
    private    int id;
    public User(){
        this.id = 0;
        this.name = "pintu";
        this.age = 29;
    }

    public User(int id, String name, int age) {
        this.name = name;
        this.age = age;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getId() {
        return id;
    }
}
