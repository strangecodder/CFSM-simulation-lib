package components;

import java.util.List;

public class FiniteStateMachine <E, C>{
    private volatile State<E, C> currentState;
    private State<E, C> initialState;
    private final List<State<E, C>> states;
    private final List<Transition<E, C>> transitions;
    // лист событий (?)

    public  FiniteStateMachine(State<E, C> initialState, List<State<E, C>> states, List<Transition<E, C>> transitions) {
        this.initialState = initialState;
        this.states = states;
        this.transitions = transitions;
    }

}
