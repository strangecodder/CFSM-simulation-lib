package components;

import util.Context;
import util.Delay;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class Transition <E, C>{
    private final State<E, C> destinationState;
    private final E event;
    private Delay delay;
    private final Consumer<Context<C>> action;
    private final Predicate<Context<C>> condition;

    public  Transition(State<E, C> destinationState, Consumer<Context<C>> action,Predicate<Context<C>> condition, E event) {
        this.destinationState = destinationState;
        this.action = action;
        this.condition = condition;
        this.event = event;
    }

    public  Transition(State<E, C> destinationState, Consumer<Context<C>> action,Predicate<Context<C>> condition, E event, Delay delay) {
        this.destinationState = destinationState;
        this.action = action;
        this.condition = condition;
        this.event = event;
        this.delay = delay;
    }

    public Consumer<Context<C>> getAction() {
        return action;
    }

    public Predicate<Context<C>> getCondition() {
        return condition;
    }

    public E getEvent() {
        return event;
    }

    public Delay getDelay() {
        return delay;
    }

    public State<E, C> getDestinationState() {
        return destinationState;
    }
}
