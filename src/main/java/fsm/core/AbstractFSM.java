package fsm.core;

import fsm.api.State;
import fsm.api.machines.FiniteStateMachine;

import java.util.Map;

public abstract class AbstractFSM<E,C> implements FiniteStateMachine<E,C> {
    protected String name;
    protected State<E, C> initialStateImpl;
    protected Map<String, State<E,C>> stateMap;
    protected Context<C,E> context;

    public AbstractFSM(State<E, C> initialStateImpl,
                       Map<String, State<E,C>> stateMap,
                       Context<C,E> context) {
        this.initialStateImpl = initialStateImpl;
        this.stateMap = stateMap;
        this.context = context;
    }

    @Override
    public State<E, C> getInitialState() {
        return initialStateImpl;
    }

    @Override
    public State<E, C> getStateByName(String stateName) {
        return stateMap.getOrDefault(stateName, null);
    }

    public  Map<String, State<E,C>> getStateMap() {
        return stateMap;
    }

    public String getName() {
        return name;
    }
}