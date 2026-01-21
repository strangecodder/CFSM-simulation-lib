package fsm.api.machines;

import fsm.api.State;

import java.util.Map;

public interface FiniteStateMachine<E,C> {
    State<E, C> getInitialState();
    Map<String, State<E,C>> getStateMap();
}
