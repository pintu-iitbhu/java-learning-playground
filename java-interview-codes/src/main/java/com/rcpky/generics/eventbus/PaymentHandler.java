package com.rcpky.generics.eventbus;

public class PaymentHandler implements  EventHandler<PaymentEvent> {
    @Override
    public void handle(PaymentEvent event) {
        System.out.println("PaymentHandler: " + event.paymentId + " " + event.amount);
    }
}
