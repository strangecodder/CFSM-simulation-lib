package fsm.api;

import fsm.core.ChannelImpl;
import fsm.core.CommunicationType;

public interface CommunicationTransition<E>  extends Transition<E> {
    void setCommunicationType(CommunicationType communicationType);

    void setChannel(Channel<Object> channel);

    CommunicationType getCommunicationType();

    Channel<?> getChannel();

    Object getSendValue();
}
