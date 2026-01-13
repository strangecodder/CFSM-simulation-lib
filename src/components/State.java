package components;

import util.Context;
import util.Event;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class State <E, C>{
    private final String stateName;
    private List<Transition<E, C>> transitions;

    private final Function<Context<C>, Event<E>> entryAction;
    private Consumer<Context<C>> endStateAction;
    private final boolean endState;
    private final boolean listening;

    public State(String stateName, Function<Context<C>, Event<E>> entryAction, boolean endState) {
        this.stateName = stateName;
        this.entryAction = entryAction;
        this.endState = endState;
        listening = false;
    }

    public State(String stateName, Function<Context<C>, Event<E>> entryAction, boolean endState, Consumer<Context<C>> endStateAction) {
        this.stateName = stateName;
        this.entryAction = entryAction;
        this.endState = endState;
        this.endStateAction = endStateAction;
        listening = false;
    }

    public State(String stateName,
                 Function<Context<C>,
                 Event<E>> entryAction,
                 boolean endState,
                 Consumer<Context<C>> endStateAction,
                 boolean listening) {
        this.stateName = stateName;
        this.entryAction = entryAction;
        this.endState = endState;
        this.endStateAction = endStateAction;
        this.listening = listening;
    }

    public String getStateName() {
        return stateName;
    }

    public List<Transition<E, C>> getTransitions() {
        return transitions;
    }

    public Function<Context<C>, Event<E>> getEntryAction() {
        return entryAction;
    }

    public void setTransitions(List<Transition<E, C>> transitions) {
        this.transitions = transitions;
    }

    public boolean isEndState() {
        return endState;
    }

    public Consumer<Context<C>> getEndStateAction() {
        return endStateAction;
    }

    public boolean isListening() {
        return listening;
    }

    public String toString(){
        return stateName;
    }
}
