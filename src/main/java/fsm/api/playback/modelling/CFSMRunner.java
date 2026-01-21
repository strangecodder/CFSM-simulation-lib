package fsm.api.playback.modelling;

import co.paralleluniverse.fibers.SuspendExecution;
import desmoj.core.simulator.Model;
import desmoj.core.simulator.SimProcess;
import desmoj.core.simulator.TimeInstant;
import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.exceptions.DeadlockException;
import fsm.core.CommunicationType;
import fsm.core.Context;

import java.util.Comparator;
import java.util.List;

public class CFSMRunner<E,C> extends SimProcess {
    private final CommunicationFiniteStateMachineImpl<E,C> cfsm;
    private volatile State<E,C> currentState;
    private final Context<C,E> context;

    public CFSMRunner(Model owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachineImpl<E,C> cfsm,
                      C context) {
        super(owner, name, showInTrace);
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
    }

    private void stepState() {
        if (currentState.isEndState()) {
            // todo: добавить остановку пероцесса
            //stop();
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
                //todo: отсылка
                Object payload = transition.getSendValue();
                transition.getChannel().send(payload);
            }

            if (transition.getDelay() != null) {
                // todo: подумать над try catch
                hold( new TimeInstant( transition.getDelay().getDelayValue() ) );
            }

            currentState = cfsm.getStateMap().get(transition.getDestinationState());

            if (currentState.getEntryAction() != null) {
                currentState.getEntryAction().accept(context);
            }
            return true;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void lifeCycle() throws SuspendExecution {
        stepState();
    }
}
