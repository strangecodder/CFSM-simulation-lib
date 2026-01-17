package fsm.components;

import fsm.util.Context;

import java.util.List;
import java.util.Map;

public abstract class AbstractFSM<E,C> {
    protected String name;
    protected State<E, C> initialState;
    protected Map<String, State<E,C>> stateMap;
    protected List<Transition<E,C>> transitions;
    protected Context<C> context;

    public AbstractFSM(State<E, C> initialState,
                       Map<String, State<E,C>> stateMap,
                       List<Transition<E, C>> transitions,
                       Context<C> context) {
        this.initialState = initialState;
        this.stateMap = stateMap;
        this.transitions = transitions;
        this.context = context;
    }

    public State<E, C> getInitialState() {
        return initialState;
    }

    public Map<String, State<E,C>> getStateMap() {
        return stateMap;
    }

    public List<Transition<E,C>> getTransitions(String stateName){
        return transitions.stream().filter(transition -> transition.getSourceStateName().equals(stateName)).toList();
    }

    public void setContext(Context<C> context) {
        this.context = context;
    }

    public Context<C> getContext() {
        return context;
    }
}
