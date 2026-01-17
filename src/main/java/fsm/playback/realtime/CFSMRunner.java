package fsm.playback.realtime;

import fsm.components.CommunicationFiniteStateMachine;
import fsm.components.State;
import fsm.components.Transition;
import fsm.exceptions.DeadlockException;
import fsm.util.CommunicationType;
import fsm.util.Context;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class CFSMRunner<E,C> implements Runnable {
    private CommunicationFiniteStateMachine<E,C> cfsm;
    private volatile State<E,C> currentState;
    private long stepValue = 50;
    private AtomicBoolean isRunning = new AtomicBoolean(false);
    private Context<C> context;
    private ExecutorService executor;

    private final CyclicBarrier barrier;

    public CFSMRunner(CommunicationFiniteStateMachine<E,C> cfsm,  C context, CyclicBarrier barrier) {
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        executor = Executors.newSingleThreadExecutor();
        this.barrier = barrier;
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

    private void stepState() {
        if (currentState.isEndState()) {
            stop();
            return;
        }

        List<Transition<E, C>> transitions = cfsm.getTransitions(currentState.getStateName());

        if (transitions.isEmpty()) {
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<Transition<E, C>> communicationTransitions = transitions.stream()
                .filter(t -> t.getChannel() != null)
                .toList();

        if (!communicationTransitions.isEmpty()) {
            List<Transition<E, C>> priorityTransition = communicationTransitions.stream()
                    .sorted(Comparator
                            .comparing((Transition<E,C> tr)->tr.getCommunicationType()!=null && tr.getCommunicationType() == cfsm.getCommunicationPriority())
                            .reversed()).toList();

            for (Transition<E, C> t : priorityTransition) {
                if(transitionAction(t)){
                    return;
                }
            }
        }
    }

    private boolean transitionAction(Transition<E, C> transition){
        try {
            if (transition.getCommunicationType().equals(CommunicationType.RECEIVE)) {

                if (transition.getChannel().getQueue().isEmpty()) {
                    return false;
                } else {
                    if (!transition.getChannel().getQueue().poll().equals(transition.getEvent())) {
                        return false;
                    }
                }

            } else if (transition.getCommunicationType().equals(CommunicationType.SEND)) {
                //todo: отсылка
                Object payload = null;
                try {
                    payload = transition.getSendAction().apply(context);
                    transition.getChannel().send(payload);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException();
                }


            }

            if (transition.getDelay() != null) {
                // todo: подумать над try catch
                try {
                    Thread.sleep(transition.getDelay().getDelayValue());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            //context.addAction(transition.getEvent());
            //System.out.println("statemap " + cfsm.getStateMap().size() + " | "+transition.getDestinationState());
            currentState = cfsm.getStateMap().get(transition.getDestinationState());

            if (currentState.getEntryAction() != null) {
                currentState.getEntryAction().accept(context);
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException();
        }
        }

        private int tick = 1;

    @Override
    public void run() {
        try {
            //barrier.await();
            while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
                try {
                    stepState();
                    //Thread.sleep(stepValue);
                    barrier.await();
                    //System.out.println("Tick: " + (++tick) );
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
