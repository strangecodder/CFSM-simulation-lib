package fsm.api.playback.realtime;

import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.core.StateImpl;
import fsm.core.TransitionImpl;
import fsm.exceptions.DeadlockException;
import fsm.core.CommunicationType;
import fsm.core.Context;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class CFSMRunner<E,C> implements Runnable {
    private final CommunicationFiniteStateMachineImpl<E,C> cfsm;
    private volatile State<E,C> currentState;
    private AtomicBoolean isRunning = new AtomicBoolean(false);
    private final Context<C,E> context;
    private final ExecutorService executor;

    private CyclicBarrier barrier;

    public CFSMRunner(CommunicationFiniteStateMachineImpl<E,C> cfsm, C context) {
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        executor = Executors.newSingleThreadExecutor();
    }

    // конструктор для синхронизации тиков
    public CFSMRunner(CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context,
                      CyclicBarrier barrier) {
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        executor = Executors.newSingleThreadExecutor();
        this.barrier = barrier;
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

    private void stepState() {
        if (currentState.isEndState()) {
            stop();
            return;
        }

        List<CommunicationTransition<E>> transitionImpls = cfsm.getTransitions(currentState.getStateName());

        if (transitionImpls.isEmpty()) {
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<CommunicationTransition<E>> communicationTransitionImpls = transitionImpls.stream()
                .filter(t -> t.getChannel() != null)
                .toList();

        if (!communicationTransitionImpls.isEmpty()) {
            List<CommunicationTransition<E>> priorityTransitionImpl = communicationTransitionImpls.stream()
                    .sorted(Comparator
                            .comparing((CommunicationTransition<E> tr)->tr.getCommunicationType()!=null && tr.getCommunicationType() == cfsm.getCommunicationPriority())
                            .reversed()).toList();

            for (CommunicationTransition<E> t : priorityTransitionImpl) {
                if(transitionAction(t)){
                    return;
                }
            }
        }
    }

    private boolean transitionAction(CommunicationTransition<E> transitionImpl){
        try {
            if (transitionImpl.getCommunicationType().equals(CommunicationType.RECEIVE)) {

                if (transitionImpl.getChannel().getQueue().isEmpty()) {
                    return false;
                } else {
                    if (!transitionImpl.getChannel().poll().equals( transitionImpl.getEvent() ) ) {
                        return false;
                    }
                }

                context.recordSequence(transitionImpl.getEvent());
            } else if (transitionImpl.getCommunicationType().equals(CommunicationType.SEND)) {
                Object payload = transitionImpl.getSendValue();
                transitionImpl.getChannel().send(payload);
            }

            if (transitionImpl.getDelay() != null) {
                Thread.sleep(transitionImpl.getDelay().getDelayValue());
            }

            currentState = cfsm.getStateMap().get(transitionImpl.getDestinationState());

            if (currentState.getEntryAction() != null) {
                currentState.getEntryAction().accept(context);
            }
            return true;
        }catch (InterruptedException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        try {
            while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
                try {
                    stepState();

                    if( barrier!=null ) {
                        barrier.await();
                    }

                } catch (InterruptedException e) {
                    e.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            stop();
        }
    }
}
