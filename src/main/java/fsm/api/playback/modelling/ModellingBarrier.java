package fsm.api.playback.modelling;

import co.paralleluniverse.fibers.SuspendExecution;
import desmoj.core.simulator.SimProcess;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class ModellingBarrier{
    private volatile AtomicInteger processNumber;
    private final List<SimProcess> processes;

    public ModellingBarrier(int processNumber) {
        this.processNumber = new AtomicInteger(processNumber);
        processes = new CopyOnWriteArrayList<>();
    }

    public ModellingBarrier() {
        this.processNumber = new AtomicInteger(0);
        processes = new CopyOnWriteArrayList<>();
    }

    public void incrementProcessNumber() {
        processNumber.getAndIncrement();
    }

    public void decrement(){
        processNumber.decrementAndGet();
        if( processes.size()==processNumber.get()) {
            processes.forEach(SimProcess::activate);
            processes.clear();
        }
    }

    public void await(SimProcess simProcess) throws SuspendExecution {
        if( processes.size()==processNumber.get()-1) {
            processes.forEach(SimProcess::activate);
            processes.clear();
        } else {
            processes.add(simProcess);
            simProcess.passivate();
        }
    }
}
