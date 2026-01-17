package fsm.builder;

import fsm.components.FiniteStateMachine;
import fsm.components.State;
import fsm.components.Transition;
import fsm.exceptions.InitialStateException;
import fsm.util.Context;

import java.util.List;

public class FiniteStateMachineBuilder <E, C> extends AbstractFSMBuilder<FiniteStateMachineBuilder<E,C>,E, C> {

    public static <E, C> FiniteStateMachineBuilder<E, C> builder(){
        return new FiniteStateMachineBuilder<>();
    }

    public StateBuilder<E,C,FiniteStateMachineBuilder<E,C>> initialState(String stateName){
        initialStateName = stateName;
        return new StateBuilder<>(stateName, this);
    }

    public FiniteStateMachineBuilder<E, C> initialContext(C context){
        this.context = new Context<>(context);
        return this;
    }

    public StateBuilder<E,C,FiniteStateMachineBuilder<E,C>> state(String name){
        return new StateBuilder<>(name, this);
    }

    public FiniteStateMachine<E,C> build(){

        if(!stateMap.containsKey(initialStateName)){
            throw new InitialStateException("Initial state name is null");
        }

        return new FiniteStateMachine<>( stateMap.get(initialStateName), stateMap, transitions, context );
    }

    @Override
    public void addState(String stateName, State<E,C> state){
        stateMap.put(stateName, state);
    }

    @Override
    public void addTransitions(List<Transition<E, C>> transitions){
        if(transitions.stream().anyMatch(this.transitions::contains)){
            throw new IllegalArgumentException("Transitions already exist");
        }

        this.transitions.addAll(transitions);
    }
}
