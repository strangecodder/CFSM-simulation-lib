package fsm.core;

import fsm.api.Channel;
import fsm.api.CommunicationTransition;

public class CommunicationTransitionImpl<E> extends AbstractTransition<E> implements CommunicationTransition<E> {
    private CommunicationType communicationType;
    private Channel<?> channel;
    private final Object sendValue;

    public CommunicationTransitionImpl(String sourceStateName,
                                       String destinationStateName,
                                       E event,
                                       Delay delay,
                                       CommunicationType communicationType,
                                       Channel<?> channel,
                                       Object sendValue) {
        super(sourceStateName, destinationStateName, event, delay);
        this.communicationType = communicationType;
        this.channel = channel;
        this.sendValue = sendValue;
    }

    @Override
    public void setCommunicationType(CommunicationType communicationType) {
        this.communicationType = communicationType;
    }

    @Override
    public void setChannel(Channel<Object> channel) {
        this.channel = channel;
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
    public Object getSendValue() {
        return sendValue;
    }
}
