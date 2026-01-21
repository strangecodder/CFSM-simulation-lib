package fsm.core;

import fsm.api.Transition;

public abstract class AbstractTransition<E> implements Transition<E> {
    protected final String sourceStateName;
    protected final String destinationState;
    protected final E event;
    private final Delay delay;

    public AbstractTransition(String sourceStateName, String destinationStateName, E event, Delay delay) {
        this.sourceStateName = sourceStateName;
        this.destinationState = destinationStateName;
        this.event = event;
        this.delay = delay;
    }

    @Override
    public String getSourceStateName() {
        return sourceStateName;
    }

    @Override
    public String getDestinationState() {
        return destinationState;
    }

    @Override
    public E getEvent() {
        return event;
    }

    @Override
    public Delay getDelay() {
        return delay;
    }
}
