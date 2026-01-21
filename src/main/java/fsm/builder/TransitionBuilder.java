package fsm.builder;

import fsm.core.TransitionImpl;
import fsm.core.Delay;

public class TransitionBuilder<E, C,Root extends FiniteStateMachineBuilder<E,C>> extends AbstractTransitionBuilder<E,C,Root>  {

    public TransitionBuilder(String sourceStateName,StateBuilder<E,C,Root,TransitionBuilder<E,C,Root>> parent,Root root) {
        super(sourceStateName,parent,root);
    }

    public TransitionBuilder(String sourceStateName,Root root) {
        super(sourceStateName,root);
    }

    public TransitionBuilder<E,C,Root> onEvent(E event){
        this.event = event;
        return this;
    }

    public TransitionBuilder<E,C,Root> withDelay(long delay){
        this.delay = new Delay(delay);
        return this;
    }

    public TransitionBuilder<E,C,Root> to(String stateName){
        destinationStateName = stateName;
        return this;
    }

    void reset(){
        destinationStateName = null;
        event = null;
        delay = null;
    }

    public StateBuilder<E,C,Root,TransitionBuilder<E,C,Root>> endConfigure(){
        TransitionImpl<E> transitionImpl = new TransitionImpl<>( sourceStateName, destinationStateName, event, delay );

        root.addTransition(transitionImpl);
        reset();

        return (StateBuilder<E, C, Root, TransitionBuilder<E, C, Root>>) parentStateBuilder;
    }
}
