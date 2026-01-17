package fsm.builder;

import fsm.components.Channel;
import fsm.components.Message;
import fsm.components.Transition;
import fsm.util.CommunicationType;
import fsm.util.Context;
import fsm.util.Delay;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class TransitionBuilder<E, C, T extends AbstractFSMBuilder<T,E,C>>{
    private String sourceStateName;
    private String destinationStateName;
    private E event;
    private Delay delay;
    // канал для прослушивания
    private Channel<?> channel;
    private CommunicationType communicationType;
    private Consumer<Context<C>> action;
    private Predicate<Context<C>> condition;
    private final StateBuilder<E,C,T> parentBuilder;
    private Function<Context<C>, Object> sendAction;

    public TransitionBuilder(StateBuilder<E,C,T> parentBuilder, String sourceStateName){
        this.parentBuilder = parentBuilder;
        this.sourceStateName = sourceStateName;
    }

    public TransitionBuilder<E,C,T> onEvent(E event){
        this.event = event;
        return this;
    }

    public TransitionBuilder<E,C,T> onCondition(Predicate<Context<C>> condition){
        this.condition = condition;
        return this;
    }

    public TransitionBuilder<E,C,T> withAction(Consumer<Context<C>> action){
        this.action = action;
        return this;
    }

    public TransitionBuilder<E,C,T> sendTo(Channel<?> channel, Function<Context<C>, Object> action){
        this.channel = channel;

        if( condition!=null ){
            throw new RuntimeException("condition already set");
        }

        sendAction = action;

        communicationType = CommunicationType.SEND;
        return this;
    }

    public TransitionBuilder<E,C,T> listenOn(Channel<?> channel){
        this.channel = channel;

        if( action!=null ){
            throw new RuntimeException("action already set");
        }

        if( condition!=null ){
            throw new RuntimeException("condition already set");
        }

        action = context -> {
            if( !channel.getQueue().isEmpty() ){
                Message<Object> payload = (Message<Object>) channel.poll();
                context.setPayload(payload.payload());
            }else {
                context.setPayload(null);
            }
        };

        communicationType = CommunicationType.RECEIVE;

        return this;
    }

    public TransitionBuilder<E,C,T> withDelay(long delay){
        this.delay = new Delay(delay);
        return this;
    }

    public TransitionBuilder<E,C,T> to(String stateName){
        destinationStateName = stateName;
        return this;
    }

    public StateBuilder<E,C,T> endConfigure(){
        Transition<E, C> transition = new Transition<>( sourceStateName, destinationStateName, event, action, condition, delay );

        if( communicationType!=null){
            transition.setChannel( ( Channel<Object> )channel);
        }


        transition.setCommunicationType(communicationType);
        transition.setSendAction(sendAction);

        parentBuilder.addTransition(transition);

        return parentBuilder;
    }
}
