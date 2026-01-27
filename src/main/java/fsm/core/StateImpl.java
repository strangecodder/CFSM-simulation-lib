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

    @Override
    public String getStateName() {
        return stateName;
    }

    @Override
    public Consumer<Context<C,E>> getEntryAction() {
        return entryAction;
    }

    @Override
    public boolean isEndState() {
        return endState;
    }
}
