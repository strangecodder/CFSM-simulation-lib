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
import org.deckfour.xes.model.XEvent;
import org.deckfour.xes.model.XTrace;
import org.deckfour.xes.model.impl.XAttributeLiteralImpl;

import java.util.Comparator;
import java.util.List;

public class CFSMRunner<E,C> extends SimProcess {
    private String processName;
    private final CommunicationFiniteStateMachineImpl<E,C> cfsm;
    private volatile State<E,C> currentState;
    private final Context<C,E> context;
    private ModellingBarrier barrier;

    private ModelRunner modelRunner;
    private XTrace trace;
    private boolean traceFlag = false;

    public CFSMRunner(ModelRunner owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context,String processName,XTrace trace) {
        super(owner, name, showInTrace);
        modelRunner = owner;
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        barrier = new ModellingBarrier();
        this.processName = processName;
        this.trace = trace;
        this.traceFlag = true;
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

        if (transitions.isEmpty()) {
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<CommunicationTransition<E>> communicationTransitions = transitions.stream()
                .filter(t -> t.getChannel() != null)
                .toList();

        if (!communicationTransitions.isEmpty()) {
            List<CommunicationTransition<E>> priorityTransition = communicationTransitions.stream()
                    .sorted(Comparator
                            .comparing((CommunicationTransition<E> tr)->tr.getCommunicationType()!=null && tr.getCommunicationType() == cfsm.getCommunicationPriority())
                            .reversed()).toList();

            for (CommunicationTransition<E> t : priorityTransition) {
                if(transitionAction(t)){
                    return;
                }
            }
        }
    }

    private boolean transitionAction(CommunicationTransition<E> transition){
        try {
            if (transition.getCommunicationType().equals(CommunicationType.RECEIVE)) {
                if (transition.getChannel().getQueue().isEmpty()) {
                    return false;
                } else {
                    if (!transition.getChannel().poll().equals( transition.getEvent() ) ) {
                        return false;
                    }
                }
                context.recordSequence(transition.getEvent());
            } else if (transition.getCommunicationType().equals(CommunicationType.SEND)) {
                Object payload = transition.getSendValue();
                transition.getChannel().send(payload);
            }

            XEvent event;
            if( traceFlag ){
                event = modelRunner.factory.createEvent();
                event.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", transition.getEvent().toString()));
                event.getAttributes().put("concept:position", new XAttributeLiteralImpl("concept:position", currentState.getStateName()));
                long startEvent = modelRunner.getStartDateTime().getTime() + (long) modelRunner.getModel().presentTime().getTimeAsDouble();

                event.getAttributes().put("timestamp:start", modelRunner.factory.createAttributeTimestamp("timestamp:end", startEvent, null));
                if( transition.getDelay()!=null ){
                    long endTime = modelRunner.getStartDateTime().getTime() + transition.getDelay().getDelayValue();
                    event.getAttributes().put("timestamp:end", modelRunner.factory.createAttributeTimestamp("timestamp:end", endTime, null));
                }
                trace.add(event);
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
