package builder;

import components.AbstractFSM;
import components.State;
import components.Transition;
import util.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class StateBuilder <E, C, T extends AbstractFSMBuilder<T,E,C>>{
    private final String stateName;
    private Consumer<Context<C>> entryAction;
    private final List<Transition<E, C>> transitions = new ArrayList<>();
    private final T parentBuilder;
    private boolean endState = false;

    public StateBuilder(String stateName, T parentBuilder){
        this.stateName = stateName;
        this.parentBuilder = parentBuilder;
    }

    public StateBuilder<E,C,T> entryAction(Consumer<Context<C>> entryAction){

        if(entryAction == null){
            throw new RuntimeException("entryAction is null");
        }

        this.entryAction = entryAction;

        return this;
    }

    public StateBuilder<E,C,T> endState(){
        endState = true;
        return this;
    }

    public TransitionBuilder<E, C,T> addTransition(){
        return new TransitionBuilder<>(this, stateName);
    }

    void addTransition(Transition<E, C> transition){
        transitions.add(transition);
    }

    public T buildState(){
        parentBuilder.addState(stateName, new State<>(stateName, entryAction, endState));
        parentBuilder.addTransitions(transitions);
        return parentBuilder;
    }
}
