package fsm.api.machines;

import fsm.api.CommunicationTransition;
import fsm.core.CommunicationType;

import java.util.List;

public interface CommunicationFiniteStateMachine<E,C> extends FiniteStateMachine<E,C>{
    CommunicationType getCommunicationPriority();
    //List<CommunicationTransition<E>> getTransitions();
}
