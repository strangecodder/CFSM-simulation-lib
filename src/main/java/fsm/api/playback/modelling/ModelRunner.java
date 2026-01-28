package fsm.api.playback.modelling;

import desmoj.core.simulator.Model;
import desmoj.core.simulator.TimeSpan;
import fsm.core.CommunicationFiniteStateMachineImpl;

import java.util.ArrayList;
import java.util.List;

public class ModelRunner extends Model {
    private String description;
    private final List<CFSMRunner<?,?>> runners;
    private final ModellingBarrier barrier;

    public ModelRunner(String modelName, boolean traceFlag, boolean debugFlag) {
        super(null, modelName, traceFlag, debugFlag);
        barrier = new ModellingBarrier();
        runners = new ArrayList<>();
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public void doInitialSchedules() {

    }

    @Override
    public void init() {

    }

    @SuppressWarnings("unchecked")
    public void  scheduleProcess(CommunicationFiniteStateMachineImpl<?,?> cfsm, Object context, String name, TimeSpan timeSpan) {
        CFSMRunner<?,?> runner = new CFSMRunner(this,name,true,cfsm,context, name);
        runners.add(runner);
        runner.activate(timeSpan);
        barrier.incrementProcessNumber();
        runner.addBarrier(barrier);
    }
}
