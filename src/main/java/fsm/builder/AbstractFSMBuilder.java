package fsm.builder;

import fsm.api.State;
import fsm.api.Transition;
import fsm.core.StateImpl;
import fsm.core.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractFSMBuilder<E,C,TransitionType extends Transition<E>>{
    protected String initialStateName;
    protected final Map<String, State<E, C>> stateMap = new HashMap<>();
    protected Context<C,E> context;
    protected final List<TransitionType> transitions = new ArrayList<>();

    public AbstractFSMBuilder(){}

    protected void addState(String stateName, StateImpl<E, C> stateImpl){
        stateMap.put(stateName, stateImpl);
    }
    protected abstract void validate();
    protected abstract void addTransition(TransitionType transition);
}
