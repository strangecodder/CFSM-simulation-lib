package fsm.core;

import fsm.api.Channel;
import fsm.api.CommunicationTransition;

public class CommunicationTransitionImpl<E> extends AbstractTransition<E> implements CommunicationTransition<E> {
    private CommunicationType communicationType;
    private Channel<?> channel;
    private final Object communicationValue;

    public CommunicationTransitionImpl(String sourceStateName,
                                       String destinationStateName,
                                       E event,
                                       Delay delay,
                                       CommunicationType communicationType,
                                       Channel<?> channel,
                                       Object communicationValue) {
        super(sourceStateName, destinationStateName, event, delay);
        this.communicationType = communicationType;
        this.channel = channel;
        this.communicationValue = communicationValue;
    }

    @Override
    public CommunicationType getCommunicationType() {
        return communicationType;
    }

    @Override
    public Channel<?> getChannel() {
        return channel;
    }

    @Override
    public Object getCommunicationValue() {
        return communicationValue;
    }
}
