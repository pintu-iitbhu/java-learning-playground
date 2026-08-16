package com.rcpky.functionalProgramming.functionalInterfaces.custom_supplier;

import java.util.List;
import java.util.function.Supplier;

public class CustomSupplierExample {

    public static void main(String[] args) {

        Supplier<User> supplier = ()-> new User();
        Supplier<User> userSupplier = User::new;

        Supplier<List<User>> userSupplierList = () -> List.of(
                new User(1, "Pintu", 25),
                new User(2, "Amit", 26),
                new User(3, "Rahul", 27)
        );

        System.out.println(userSupplier.get());
        System.out.println(userSupplierList.get());


        CustomSupplier customSupplier = () -> new User();
        System.out.println(customSupplier.get());

        CustomSupplier customSupplier2 = User::new;
        System.out.println(customSupplier2.get());

        CustomSupplier customSupplier3 = () -> new User(1, "Pintu", 25);
        System.out.println(customSupplier3.get());




//        ### Key Takeaways
//
//        - Supplier<T> represents () -> T.
//        - Supplier does not accept an input.
//        - Supplier.get() produces the value.
//        - The value can be produced lazily/deferred.
//        - Constructor references such as User::new can implement Supplier<User>.
//        - A Supplier passes object-creation behavior instead of an already-created object.
//        - Supplier is useful for lazy/default object creation and dependency injection.
//        - Supplier is different from Function because Function receives an input.
//        - Repeated calls to get() normally create/provide a new value depending on the supplier implementation.

    }
}
