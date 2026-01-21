package fsm.builder;

import fsm.api.State;
import fsm.core.StateImpl;
import fsm.core.Context;

import java.util.HashMap;
import java.util.Map;

public abstract class AbstractFSMBuilder<E,C>{
    protected String initialStateName;
    protected final Map<String, State<E, C>> stateMap = new HashMap<>();
    protected Context<C,E> context;

    public AbstractFSMBuilder(){}

    protected void addState(String stateName, StateImpl<E, C> stateImpl){
        stateMap.put(stateName, stateImpl);
    }
}
