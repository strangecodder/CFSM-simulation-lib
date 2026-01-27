package fsm.core;

import fsm.api.State;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class AbstractRunner<E,C> implements Runnable {
    protected State<E,C> currentState;
    protected long stepValue = 50;
    protected AtomicBoolean isRunning = new AtomicBoolean(false);
    protected final Context<C,E> context;
    protected final ExecutorService executor;

    protected AbstractRunner(State<E,C> currentState,Context<C,E> context, ExecutorService executor) {
        this.currentState = currentState;
        this.context = context;
        this.executor = executor;
    }

    protected abstract void stop();
    protected abstract void start();
    protected abstract void stepState();
}
