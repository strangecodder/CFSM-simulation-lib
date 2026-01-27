package fsm.api.machines;

import fsm.api.State;
import fsm.api.Transition;

import java.util.List;

public interface FiniteStateMachine<E,C> {
    State<E, C> getInitialState();
    State<E, C> getStateByName(String stateName);
    List<? extends Transition<E>> getTransitions(String stateName);
}
