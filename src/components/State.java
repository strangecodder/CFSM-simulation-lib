package components;

import util.Context;
import util.Event;

import java.util.List;
import java.util.function.Function;

public class State <E, C>{
    private final String stateName;
    private List<Transition<E, C>> transitions;

    private final Function<Context<C>, Event<E>> entryAction;

    public State(String stateName, Function<Context<C>, Event<E>> entryAction){
        this.stateName = stateName;
        this.transitions = transitions;
        this.entryAction = entryAction;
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
}
