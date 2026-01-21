package fsm.core;

import fsm.api.State;

import java.util.function.Consumer;

public class StateImpl<E, C> implements State<E,C> {
    private final String stateName;
    private final Consumer<Context<C,E>> entryAction;
    private final boolean endState;

    public StateImpl(String stateName, Consumer<Context<C,E>> entryAction, boolean endState) {
        this.stateName = stateName;
        this.entryAction = entryAction;
        this.endState = endState;
    }

    public String getStateName() {
        return stateName;
    }

    public Consumer<Context<C,E>> getEntryAction() {
        return entryAction;
    }

    public boolean isEndState() {
        return endState;
    }

    public String toString(){
        return stateName;
    }
}
