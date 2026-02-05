package fsm.api.playback.modelling;

import desmoj.core.simulator.Model;
import desmoj.core.simulator.TimeSpan;
import fsm.core.CommunicationFiniteStateMachineImpl;
import org.deckfour.xes.factory.XFactory;
import org.deckfour.xes.factory.XFactoryRegistry;
import org.deckfour.xes.model.XLog;
import org.deckfour.xes.model.XTrace;
import org.deckfour.xes.model.impl.XAttributeLiteralImpl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ModelRunner extends Model {
    private String description;
    private Timestamp startTime;
    private final List<CFSMRunner<?,?>> runners;
    private final ModellingBarrier barrier;

    public XFactory factory;
    public XLog log;

    private boolean traceFlag;

    public ModelRunner(String modelName, boolean traceFlag, boolean debugFlag) {
        super(null, modelName, false, debugFlag);
        barrier = new ModellingBarrier();
        runners = new ArrayList<>();
        factory = XFactoryRegistry.instance().currentDefault();
        this.traceFlag = traceFlag;
        if( traceFlag ) {
            log = factory.createLog();
            log.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", modelName));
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

    @SuppressWarnings("unchecked")
    public void  scheduleProcess(CommunicationFiniteStateMachineImpl<?,?> cfsm, Object context, String name, TimeSpan timeSpan) {
        CFSMRunner<?,?> runner;
        if( traceFlag ){
            XTrace trace = factory.createTrace();
            log.add(trace);
            trace.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", name));
            runner = new CFSMRunner(this,name,true,cfsm,context, name,trace);
        }else {
            runner = new CFSMRunner(this,name,true,cfsm,context, name);
        }

        runners.add(runner);
        runner.activate(timeSpan);
        // todo: исправить инкремент именно во время активации
        barrier.incrementProcessNumber();
        runner.addBarrier(barrier);
    }
}