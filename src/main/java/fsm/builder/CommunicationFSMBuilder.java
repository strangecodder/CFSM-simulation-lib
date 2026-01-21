package fsm.builder;

import fsm.core.ChannelImpl;
import fsm.api.CommunicationTransition;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.exceptions.InitialStateException;
import fsm.core.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommunicationFSMBuilder<E,C> extends AbstractFSMBuilder<E,C> {
    private final Map<CommunicationTransition<E>, ChannelImpl<Object>> channelMap = new ConcurrentHashMap<>();
    private final List<CommunicationTransition<E>> transitions = new ArrayList<>();
    public static <E, C> CommunicationFSMBuilder<E, C> builder(){
        return new CommunicationFSMBuilder<>();
    }

    public CommunicationFSMBuilder<E, C> initialContext(C context){
        this.context = new Context<>(context);
        return this;
    }

    public StateBuilder<E,C,CommunicationFSMBuilder<E,C>,CommunicationTransitionBuilder<E,C,CommunicationFSMBuilder<E,C>>> initialState(String name){
        initialStateName = name;
        return new StateBuilder<>(name, this,new CommunicationTransitionBuilder<E,C,CommunicationFSMBuilder<E,C>>(name,this));
    }

    public StateBuilder<E,C,CommunicationFSMBuilder<E,C>,CommunicationTransitionBuilder<E,C,CommunicationFSMBuilder<E,C>>> state(String name){
        return new StateBuilder<>(name, this,new CommunicationTransitionBuilder<E,C,CommunicationFSMBuilder<E,C>>(name,this));
    }

    public CommunicationFiniteStateMachineImpl<E,C> build(){

        if(!stateMap.containsKey(initialStateName)){
            throw new InitialStateException("Initial state name is null");
        }

        return new CommunicationFiniteStateMachineImpl<E,C>( stateMap.get(initialStateName), stateMap, transitions,context,channelMap );
    }

    public void addTransition(CommunicationTransition transition){
        transitions.add(transition);
    }

}
