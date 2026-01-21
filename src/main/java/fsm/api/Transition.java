package fsm.api;

import fsm.core.Delay;

public interface Transition<E> {
    String getSourceStateName();

    String getDestinationState();

    E getEvent();

    Delay getDelay();
}
