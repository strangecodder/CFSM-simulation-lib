package fsm.builder;

import fsm.api.Channel;
import fsm.core.CommunicationTransitionImpl;
import fsm.core.CommunicationType;
import fsm.core.Delay;

import java.util.concurrent.TimeUnit;

public class CommunicationTransitionBuilder<E, C,Root extends CommunicationFSMBuilder<E,C>> extends AbstractTransitionBuilder<E,C,Root> {
    private Channel<?> channelImpl;
    private CommunicationType communicationType;
    private Object communicationValue;

    public CommunicationTransitionBuilder(String sourceStateName,Root root) {
        super(sourceStateName,root);
    }

    public CommunicationTransitionBuilder<E,C,Root> onEvent(E event){
        this.event = event;
        return this;
    }

    public CommunicationTransitionBuilder<E,C,Root> withDelay(long delay){
        this.delay = new Delay(delay);
        return this;
    }

    public CommunicationTransitionBuilder<E,C,Root> withDelay(long delay, TimeUnit timeUnit){
        this.delay = new Delay(delay,timeUnit);
        return this;
    }

    public CommunicationTransitionBuilder<E,C,Root> to(String stateName){
        destinationStateName = stateName;
        return this;
    }

    public CommunicationTransitionBuilder<E,C,Root> sendTo(Channel<?> channelImpl, Object payload){
        this.channelImpl = channelImpl;

        communicationType = CommunicationType.SEND;

        communicationValue = payload;

        return this;
    }

    public CommunicationTransitionBuilder<E,C,Root> listenOn(Channel<?> channelImpl, Object payload){
        this.channelImpl = channelImpl;
        communicationType = CommunicationType.RECEIVE;
        communicationValue = payload;
        return this;
    }

    void reset(){
        destinationStateName = null;
        event = null;
        delay = null;
        communicationType = null;
        channelImpl = null;
        communicationValue = null;
    }

    @SuppressWarnings("unchecked")
    public StateBuilder<E,C,Root,CommunicationTransitionBuilder<E,C,Root>> endConfigure(){
        CommunicationTransitionImpl<E> transition= new CommunicationTransitionImpl<>( sourceStateName, destinationStateName, event, delay,communicationType, channelImpl,communicationValue);

        root.addTransition(transition);

        return (StateBuilder<E, C, Root, CommunicationTransitionBuilder<E, C, Root>>) parentStateBuilder;
    }
}