package com.rcpky.generics.eventbus;

public class EventBusDemo {

    //Why is EventHandler<T> generic?
    //Why is T bounded by Event?
    //Why do we need Class<T>?
    //Explain Class<? extends Event>.
    //Explain EventHandler<? extends Event>.
    //Why can't we use Map<Class<?>, List<Object>>?
    //Where does type erasure affect this design?
    //Why is there an unchecked cast?
    //Can we eliminate the unchecked cast?
    //What happens with event inheritance?
    //How would you support multiple handlers?
    //How would you implement unregister()?
    //How would you make this thread-safe?
    //What happens if a handler throws an exception?
    //Should handlers execute synchronously or asynchronously?
    //How would you prevent one slow handler from blocking others?

    public  static void main(String[] args) {

        EventBus eventBus = new EventBus();
        eventBus.registerHandler(new UserCreatedHandler(), UserCreatedEvent.class);
        eventBus.registerHandler(new PaymentHandler(), PaymentEvent.class);
        eventBus.publish(new UserCreatedEvent(1L));
        eventBus.publish(new PaymentEvent("123", 100L));

        eventBus.publish(new InternationalPaymentEvent("12364576", 100L));
    }
}
