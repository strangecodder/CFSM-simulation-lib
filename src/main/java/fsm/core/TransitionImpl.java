package fsm.core;

// todo: разделить по интерфейсам
public class TransitionImpl<E> extends AbstractTransition<E>{
    public TransitionImpl(String sourceStateName,
                          String destinationState,
                          E event,
                          Delay delay) {
        super(sourceStateName,destinationState,event,delay);
    }
}
