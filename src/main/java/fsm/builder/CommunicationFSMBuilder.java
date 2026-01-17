package fsm.builder;

import fsm.components.Channel;
import fsm.components.CommunicationFiniteStateMachine;
import fsm.components.Transition;
import fsm.exceptions.InitialStateException;
import fsm.util.Context;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommunicationFSMBuilder<E,C> extends AbstractFSMBuilder<CommunicationFSMBuilder<E,C> ,E,C> {
    private final Map<Transition<E, C>, Channel<Object>> channelMap = new ConcurrentHashMap<>();

    public static <E, C> CommunicationFSMBuilder<E, C> builder(){
        return new CommunicationFSMBuilder<>();
    }

    public StateBuilder<E,C,CommunicationFSMBuilder<E,C>> initialState(String stateName){
        initialStateName = stateName;
        return new StateBuilder<>(stateName, this);
    }

    public CommunicationFSMBuilder<E, C> initialContext(C context){
        this.context = new Context<>(context);
        return this;
    }

    public StateBuilder<E,C,CommunicationFSMBuilder<E,C>> state(String name){
        return new StateBuilder<>(name, this);
    }

    public CommunicationFiniteStateMachine<E,C> build(){

        if(!stateMap.containsKey(initialStateName)){
            throw new InitialStateException("Initial state name is null");
        }

        transitions.stream()
                   .filter(transition -> transition.getChannel()!=null)
                   .forEach(transition -> channelMap.put(transition,(Channel<Object>) transition.getChannel()));

        return new CommunicationFiniteStateMachine<>( stateMap.get(initialStateName), stateMap, transitions,context,channelMap );
    }

}
