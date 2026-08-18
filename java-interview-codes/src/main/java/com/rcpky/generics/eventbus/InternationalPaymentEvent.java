package com.rcpky.generics.eventbus;

public class InternationalPaymentEvent extends PaymentEvent{
    public InternationalPaymentEvent(String paymentId, Long amount) {
        super(paymentId, amount);
    }
}
