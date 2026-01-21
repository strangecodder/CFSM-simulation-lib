package fsm.core;

import fsm.api.State;
import fsm.api.machines.CommunicationFiniteStateMachine;
import fsm.api.CommunicationTransition;

import java.util.List;
import java.util.Map;

public class CommunicationFiniteStateMachineImpl<E, C> extends AbstractFSM<E,C> implements CommunicationFiniteStateMachine<E,C> {
    private String name;
    private Map<CommunicationTransition<E>, ChannelImpl<Object>> channels;
    private CommunicationType communicationPriority = CommunicationType.RECEIVE;
    private List<CommunicationTransition<E>> transitions;

    public CommunicationFiniteStateMachineImpl(State<E, C> initialStateImpl,
                                               Map<String, State<E, C>> stateMap,
                                               List<CommunicationTransition<E>> transitions,
                                               Context<C,E> context,
                                               Map<CommunicationTransition<E>, ChannelImpl<Object>> channels) {
        super(initialStateImpl, stateMap,context);
        this.channels = channels;
        this.transitions = transitions;
    }

    public List<CommunicationTransition<E>> getTransitions(String stateName) {
        return transitions;
    }

    @Override
    public CommunicationType getCommunicationPriority() {
        return communicationPriority;
    }


}
