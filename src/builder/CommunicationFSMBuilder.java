package builder;

import components.Channel;
import components.FiniteStateMachine;
import components.State;
import components.Transition;
import exceptions.InitialStateException;
import util.Context;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommunicationFSMBuilder<E,C> extends AbstractFSMBuilder<CommunicationFSMBuilder<E,C> ,E,C> {
    private final Map<Transition<E, C>, Channel<Object>> channelMap = new ConcurrentHashMap<>();

    public static <E, C> FiniteStateMachineBuilder<E, C> builder(){
        return new FiniteStateMachineBuilder<>();
    }

    public StateBuilder<E,C,?> initialState(String stateName){
        initialStateName = stateName;
        return new StateBuilder<>(stateName, this);
    }

    public CommunicationFSMBuilder<E, C> initialContext(C context){
        this.context = new Context<>(context);
        return this;
    }

    public StateBuilder<E,C,?> state(String name){
        return new StateBuilder<>(name, this);
    }

    public FiniteStateMachine<E,C> build(){

        if(!stateMap.containsKey(initialStateName)){
            throw new InitialStateException("Initial state name is null");
        }

        transitions.stream()
                   .filter(transition -> transition.getChannel()!=null)
                   .forEach(transition -> channelMap.put(transition,(Channel<Object>) transition.getChannel()));

        return new FiniteStateMachine<>( stateMap.get(initialStateName), stateMap, transitions,context );
    }

}
