package components;

import util.CommunicationType;
import util.Context;
import util.Delay;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Transition <E, C>{
    private final State<E, C> destinationState;
    private final E event;
    private Delay delay;
    private CommunicationType communicationType;
    private Channel<?> channel;
    private final Consumer<Context<C>> action;
    private final Predicate<Context<C>> condition;
    private Function<Context<C>, Object> sendAction;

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

    public void setCommunicationType(CommunicationType communicationType) {
        this.communicationType = communicationType;
    }

    public void setChannel(Channel<?> channel) {
        this.channel = channel;
    }

    public CommunicationType getCommunicationType() {
        return communicationType;
    }

    public Channel<?> getChannel() {
        return channel;
    }

    public void setSendAction(Function<Context<C>, Object> sendAction) {
        this.sendAction = sendAction;
    }

    public Function<Context<C>, Object> getSendAction() {
        return sendAction;
    }
}
