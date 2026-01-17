package fsm.builder;

import fsm.components.State;
import fsm.components.Transition;
import fsm.util.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractFSMBuilder<T extends AbstractFSMBuilder<T,E,C>,E,C>{
    protected String initialStateName;
    protected final List<Transition<E, C>> transitions = new ArrayList<>();
    protected final Map<String, State<E, C>> stateMap = new HashMap<>();
    protected Context<C> context;

    public AbstractFSMBuilder(){}

    protected void addState(String stateName, State<E, C> state){
        stateMap.put(stateName, state);
    }
    protected void addTransitions(List<Transition<E, C>> transitions){
        if(transitions.stream().anyMatch(this.transitions::contains)){
            throw new IllegalArgumentException("Transitions already exist");
        }

        this.transitions.addAll(transitions);
    }
}
