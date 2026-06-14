package fsm.api.playback.modelling;

import co.paralleluniverse.fibers.SuspendExecution;
import desmoj.core.simulator.SimProcess;
import desmoj.core.simulator.TimeSpan;
import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.exceptions.DeadlockException;
import fsm.core.CommunicationType;
import fsm.core.Context;
import fsm.logger.XesLogger;
import org.deckfour.xes.model.XTrace;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class CFSMRunner<E,C> extends SimProcess {
    private String processName;
    private final CommunicationFiniteStateMachineImpl<E,C> cfsm;
    private volatile State<E,C> currentState;
    private final Context<C,E> context;
    private ModellingBarrier barrier;

    // todo: вместо ранера добавить сюда начальную дату процесса
    private ModelRunner modelRunner;
    private XesLogger xesLogger;
    private XTrace trace;
    private boolean traceFlag = false;

    public CFSMRunner(ModelRunner owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context,String processName,XTrace trace,XesLogger xesLogger) {
        super(owner, name, showInTrace);
        modelRunner = owner;
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        barrier = new ModellingBarrier();
        this.processName = processName;
        this.trace = trace;
        this.traceFlag = true;
        this.xesLogger = xesLogger;
    }

    public CFSMRunner(ModelRunner owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context,String processName) {
        super(owner, name, showInTrace);
        modelRunner = owner;
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        barrier = new ModellingBarrier();
        this.processName = processName;
    }

    public CFSMRunner(ModelRunner owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context,
                      ModellingBarrier barrier) {
        super(owner, name, showInTrace);
        modelRunner = owner;
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        this.barrier = barrier;
    }

    private void stepState() {
        // todo: инкрементация в барьере
        if (currentState.isEndState()) {
            cancel();
            return;
        }

        List<CommunicationTransition<E>> transitions = cfsm.getTransitions(currentState.getStateName());

        //
//        if (transitions.isEmpty()) {
//            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
//        }

        List<CommunicationTransition<E>> communicationTransitions = transitions.stream()
                .filter(t -> t.getChannel() != null)
                .toList();

        if (!communicationTransitions.isEmpty()) {
            List<CommunicationTransition<E>> priorityTransition = transitions.stream()
                    .sorted(Comparator
                            .comparing((CommunicationTransition<E> tr)->tr.getCommunicationType()!=null && tr.getCommunicationType() == cfsm.getCommunicationPriority())
                            .reversed()).toList();

            for (CommunicationTransition<E> t : priorityTransition) {
                if(transitionAction(t)){
                    return;
                }
            }
        }else if( transitions.size() == 1 ){
            transitionAction(transitions.get(0));
        }
    }

    private boolean transitionAction(CommunicationTransition<E> transition){
        try {
            if (transition.getCommunicationType().equals(CommunicationType.RECEIVE)) {
                if (transition.getChannel().getQueue().isEmpty()) {
                    return false;
                } else {
                    Object payload = transition.getChannel().getQueue().poll();
                    if (!Objects.equals(payload, transition.getCommunicationValue())) {
                        System.out.println("Exec exception");
                        throw new DeadlockException(processName,currentState.getStateName(),transition.getCommunicationValue(),payload);
                    }
                }

            } else if (transition.getCommunicationType().equals(CommunicationType.SEND)) {
                Object payload = transition.getCommunicationValue();
                transition.getChannel().send(payload);
            }

            if( traceFlag ){
                xesLogger.logEvent(modelRunner,transition,currentState,trace);
            }

            if (transition.getDelay() != null) {
                // todo: подумать над try catch
                hold( new TimeSpan( transition.getDelay().getDelayValue(),transition.getDelay().getTimeUnit() ) );
            }

            currentState = cfsm.getStateByName(transition.getDestinationState());
            sendTraceNote(getName()+": in state " + currentState.getStateName() );

            if (currentState.getEntryAction() != null) {
                currentState.getEntryAction().accept(context);
            }
            return true;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public void addBarrier(ModellingBarrier barrier) {
        this.barrier = barrier;
    }

    @Override
    public void lifeCycle() throws SuspendExecution {
        while (this._isRunning) {
            stepState();
            if( barrier!=null) {
                barrier.await(this);
            }
        }
    }
}
