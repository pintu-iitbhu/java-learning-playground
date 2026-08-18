package com.rcpky.generics.eventbus;

public class PaymentEvent implements  Event {
    public String paymentId;
    public Long amount;

    public PaymentEvent(String paymentId, Long amount) {
        this.paymentId = paymentId;
        this.amount = amount;
    }

}
