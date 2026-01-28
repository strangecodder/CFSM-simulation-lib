package fsm.api.playback.modelling;

import co.paralleluniverse.fibers.SuspendExecution;
import desmoj.core.simulator.SimProcess;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModellingBarrier{
    private final int processNumber;
    private final List<SimProcess> processes;

    public ModellingBarrier(int processNumber) {
        this.processNumber = processNumber;
        processes = new CopyOnWriteArrayList<>();
    }

    public void await(SimProcess simProcess) throws SuspendExecution {

        if( processes.size()==processNumber-1) {
            processes.forEach(SimProcess::activate);
            processes.clear();
        } else {
            processes.add(simProcess);
            simProcess.passivate();
        }
    }
}
