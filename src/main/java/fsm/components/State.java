package fsm.components;

import fsm.util.Context;

import java.util.List;
import java.util.function.Consumer;

public class State <E, C>{
    private final String stateName;
    private List<Transition<E, C>> transitions;
    private final Consumer<Context<C>> entryAction;
    private final boolean endState;
    //todo: подумать надо ли
    private final boolean listening;

    public State(String stateName, Consumer<Context<C>> entryAction, boolean endState) {
        this.stateName = stateName;
        this.entryAction = entryAction;
        this.endState = endState;
        listening = false;
    }

    public String getStateName() {
        return stateName;
    }

    public List<Transition<E, C>> getTransitions() {
        return transitions;
    }

    public Consumer<Context<C>> getEntryAction() {
        return entryAction;
    }

    public void setTransitions(List<Transition<E, C>> transitions) {
        this.transitions = transitions;
    }

    public boolean isEndState() {
        return endState;
    }

    public boolean isListening() {
        return listening;
    }

    public String toString(){
        return stateName;
    }
}
