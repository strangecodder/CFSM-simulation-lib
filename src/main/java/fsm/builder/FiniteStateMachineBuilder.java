package fsm.builder;

import fsm.api.Transition;
import fsm.core.FiniteStateMachineImpl;
import fsm.core.StateImpl;
import fsm.exceptions.InitialStateException;

import java.util.ArrayList;
import java.util.List;

public class FiniteStateMachineBuilder <E, C> extends AbstractFSMBuilder<E,C>  {

    private List<Transition<E>> transitions =  new ArrayList<>();

    public static <E, C> FiniteStateMachineBuilder<E, C> builder(){
        return new FiniteStateMachineBuilder<>();
    }

    public StateBuilder<E,C,FiniteStateMachineBuilder<E,C>,TransitionBuilder<E,C,FiniteStateMachineBuilder<E,C>>> initialState(String name){
        initialStateName = name;
        return new StateBuilder<>(name, this,new TransitionBuilder<E,C,FiniteStateMachineBuilder<E,C>>(name,this));
    }

    public StateBuilder<E,C,FiniteStateMachineBuilder<E,C>,TransitionBuilder<E,C,FiniteStateMachineBuilder<E,C>>> state(String name){
        return new StateBuilder<>(name, this,new TransitionBuilder<E,C,FiniteStateMachineBuilder<E,C>>(name,this));
    }

    public FiniteStateMachineImpl<E,C> build(){

        if(!stateMap.containsKey(initialStateName)){
            throw new InitialStateException("Initial state name is null");
        }

        return new FiniteStateMachineImpl<>( stateMap.get(initialStateName), stateMap, transitions, context );
    }

    @Override
    public void addState(String stateName, StateImpl<E,C> stateImpl){
        stateMap.put(stateName, stateImpl);
    }

    public void addTransition(Transition<E> transition){
        transitions.add(transition);
    }
}
