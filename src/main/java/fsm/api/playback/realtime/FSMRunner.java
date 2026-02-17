package fsm.api.playback.realtime;

import fsm.api.State;
import fsm.api.Transition;
import fsm.api.machines.FiniteStateMachine;
import fsm.core.AbstractRunner;
import fsm.core.FiniteStateMachineImpl;
import fsm.exceptions.DeadlockException;
import fsm.core.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class FSMRunner<E,C> extends AbstractRunner<E,C> {
    private final FiniteStateMachine<E,C> fsm;
    private volatile State<E,C> currentState;
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    public FSMRunner(FiniteStateMachineImpl<E,C> fsm, C context, Queue<E> tape) {
        super(fsm.getInitialState(),new Context<>(context,tape),Executors.newSingleThreadExecutor());
        this.fsm = fsm;
    }

    public void setStepValue(long stepValue) {
        this.stepValue = stepValue;
    }

    public void start() {
        if (isRunning.compareAndSet(false, true)) {
            executor.submit(this);
        }
    }

    public void stop() {
        if (isRunning.compareAndSet(true, false)) {
            executor.shutdown();
        }
    }

    protected void stepState(){
        if( currentState.isEndState() ){
            stop();
            return;
        }

        List<Transition<E>> transitionImpls = new ArrayList<>( fsm.getTransitions(currentState.getStateName()) );

//        if( transitionImpls.isEmpty() ){
//            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
//        }

        List<Transition<E>> availableTransitionImpls = transitionImpls.stream()
                                 .filter(t->t.getEvent().equals(context.getCurrentEvent()))
                                 .toList();

//        if( availableTransitionImpls.isEmpty() ){
//            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
//        }

        // todo: придумать тут исключение НКА
        if( availableTransitionImpls.size() > 1 ){
            throw new RuntimeException();
        }

        Transition<E> transitionImpl = availableTransitionImpls.get(0);

        if( transitionImpl.getDelay() != null ){
            try {
                Thread.sleep( transitionImpl.getDelay().getDelayValue() );
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        context.stepSequency();

        currentState = fsm.getStateByName(transitionImpl.getDestinationState());

        if( currentState.getEntryAction() != null ){
            currentState.getEntryAction().accept(context);
        }

    }

    @Override
    public void run() {
        while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
            try {
                stepState();
                Thread.sleep(stepValue);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }
}
