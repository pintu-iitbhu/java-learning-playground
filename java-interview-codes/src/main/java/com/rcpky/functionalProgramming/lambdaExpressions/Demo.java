package com.rcpky.functionalProgramming.lambdaExpressions;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Demo {



    public  static void main(String[] args) {


        Function<Order, Stream<OrderItem>> idExtractor = order -> order.getItems().stream();
        Function<OrderItem, String> idExtractor2 = orderItem -> orderItem.getId();

        Order order = new Order(List.of(
                new OrderItem("1", "Item 1", 10, 2),
                new OrderItem("2", "Item 2", 20, 2),
                new OrderItem("3", "Item 3", 30, 2)
        ), "1");

        Order order2 = new Order(List.of(
                new OrderItem("1", "Item 1", 10, 2),
                new OrderItem("2", "Item 2", 20, 2),
                new OrderItem("3", "Item 3", 30, 2)
        ), "2");

        List<Order> orders = List.of(order, order2);

        order.getItems().stream()
                .map(OrderItem::getId)
                .collect(Collectors.toList())
                .forEach(System.out::println);

        orders.stream()
                .flatMap(idExtractor)
                .map(OrderItem::getId)
                .collect(Collectors.toList())
                .forEach(System.out::println);
    }
}
