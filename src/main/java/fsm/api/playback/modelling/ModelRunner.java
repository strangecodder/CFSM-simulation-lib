package fsm.api.playback.modelling;

import desmoj.core.simulator.Model;
import desmoj.core.simulator.TimeSpan;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.logger.XesLogger;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ModelRunner extends Model {
    private String description;
    private Timestamp startTime;
    private final List<CFSMRunner<?,?>> runners;
    private final ModellingBarrier barrier;

    private XesLogger logger;
    private boolean traceFlag;

    public ModelRunner(String modelName, boolean traceFlag, boolean debugFlag) {
        super(null, modelName, false, debugFlag);
        barrier = new ModellingBarrier();
        runners = new ArrayList<>();
        this.traceFlag = traceFlag;
        if( traceFlag ) {
            logger = new XesLogger(modelName);
        }
    }

    public ModelRunner(String modelName, boolean traceFlag, boolean debugFlag, boolean synchronizeFlag) {
        super(null, modelName, false, debugFlag);

        if( synchronizeFlag ) {
            barrier = new ModellingBarrier();
        }else {
            barrier = null;
        }

        runners = new ArrayList<>();
        this.traceFlag = traceFlag;
        if( traceFlag ) {
            logger = new XesLogger(modelName);
        }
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

    public void setStartDateTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getStartDateTime() {
        return startTime;
    }

    public XesLogger getLogger() {
        return logger;
    }

    @SuppressWarnings("unchecked")
    public void  scheduleProcess(CommunicationFiniteStateMachineImpl<?,?> cfsm, Object context, String name, TimeSpan timeSpan) {
        CFSMRunner<?,?> runner;
        if( traceFlag ){
            runner = new CFSMRunner(this,name,true,cfsm,context, name, logger.createTrace(name),logger);
        }else {
            runner = new CFSMRunner(this,name,true,cfsm,context, name);
        }

        runners.add(runner);

        if( barrier != null ) {
            barrier.incrementProcessNumber();
            runner.addBarrier(barrier);
        }

        runner.activate(timeSpan);

    }
}