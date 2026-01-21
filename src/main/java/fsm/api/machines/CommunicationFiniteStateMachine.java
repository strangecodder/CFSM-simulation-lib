package fsm.api.machines;

import fsm.core.CommunicationType;

public interface CommunicationFiniteStateMachine<E,C> extends FiniteStateMachine<E,C>{
    CommunicationType getCommunicationPriority();
}
