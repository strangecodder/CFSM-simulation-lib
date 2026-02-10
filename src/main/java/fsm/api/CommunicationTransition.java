package fsm.api;

import fsm.core.CommunicationType;

public interface CommunicationTransition<E>  extends Transition<E> {
    CommunicationType getCommunicationType();

    Channel<?> getChannel();
    
    Object getCommunicationValue();
}
