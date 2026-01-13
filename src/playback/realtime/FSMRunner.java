package playback.realtime;

import components.FiniteStateMachine;
import components.State;
import components.Transition;
import util.Context;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FSMRunner<E,C> implements Runnable {
    private FiniteStateMachine<E,C> fsm;
    private volatile State<E,C> currentState;
    private long stepValue = 50;
    private AtomicBoolean isRunning = new AtomicBoolean(false);
    private Context<C> context;
    private ExecutorService executor;

    public FSMRunner(FiniteStateMachine<E,C> fsm) {
        this.fsm = fsm;
        context = fsm.getContext();
        currentState = fsm.getInitialState();
    }

    public void setStepValue(long stepValue) {
        this.stepValue = stepValue;
    }

    public void start() {
        if (isRunning.compareAndSet(false, true)) {
            executor.submit(this);
        }
    }

    private void stepState(){
        List<Transition<E,C>> transitions = fsm.getTransitions(currentState.getStateName()).stream()
                                                                                           .filter(t->t.getCondition()==null || t.getCondition().test(context))
                                                                                           .toList();

    }

    @Override
    public void run() {
        while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
            try {

                Thread.sleep(stepValue);
            }catch (InterruptedException e){
                e.printStackTrace();
                Thread.currentThread().interrupt();
            }
        }
    }
}
