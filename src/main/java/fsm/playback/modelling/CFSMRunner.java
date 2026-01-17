package fsm.playback.modelling;

import co.paralleluniverse.fibers.SuspendExecution;
import desmoj.core.simulator.Model;
import desmoj.core.simulator.SimProcess;
import desmoj.core.simulator.TimeInstant;
import fsm.components.CommunicationFiniteStateMachine;
import fsm.components.State;
import fsm.components.Transition;
import fsm.exceptions.DeadlockException;
import fsm.util.CommunicationType;
import fsm.util.Context;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class CFSMRunner<E,C> extends SimProcess {
    private CommunicationFiniteStateMachine<E,C> cfsm;
    private volatile State<E,C> currentState;
    private Context<C> context;
    private ExecutorService executor;


    public CFSMRunner(Model owner,
                      String name,
                      boolean showInTrace,
                      CommunicationFiniteStateMachine<E,C> cfsm,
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

        List<Transition<E, C>> transitions = cfsm.getTransitions(currentState.getStateName());

        if (transitions.isEmpty()) {
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<Transition<E, C>> communicationTransitions = transitions.stream()
                .filter(t -> t.getChannel() != null)
                .toList();

        if (!communicationTransitions.isEmpty()) {
            List<Transition<E, C>> priorityTransition = communicationTransitions.stream()
                    .sorted(Comparator
                            .comparing((Transition<E,C> tr)->tr.getCommunicationType()!=null && tr.getCommunicationType() == cfsm.getCommunicationPriority())
                            .reversed()).toList();

            for (Transition<E, C> t : priorityTransition) {
                if(transitionAction(t)){
                    return;
                }
            }
        }
    }

    private boolean transitionAction(Transition<E, C> transition){
        try {
            if (transition.getCommunicationType().equals(CommunicationType.RECEIVE)) {

                if (transition.getChannel().getQueue().isEmpty()) {
                    return false;
                } else {
                    if (!transition.getChannel().getQueue().poll().equals(transition.getEvent())) {
                        return false;
                    }
                }

            } else if (transition.getCommunicationType().equals(CommunicationType.SEND)) {
                //todo: отсылка
                Object payload = null;
                try {
                    payload = transition.getSendAction().apply(context);
                    transition.getChannel().send(payload);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException();
                }


            }

            if (transition.getDelay() != null) {
                // todo: подумать над try catch
                hold( new TimeInstant( transition.getDelay().getDelayValue() ) );
//                try {
//                    Thread.sleep(transition.getDelay().getDelayValue());
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
            }

            //context.addAction(transition.getEvent());
            //System.out.println("statemap " + cfsm.getStateMap().size() + " | "+transition.getDestinationState());
            currentState = cfsm.getStateMap().get(transition.getDestinationState());

            if (currentState.getEntryAction() != null) {
                currentState.getEntryAction().accept(context);
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException();
        }
    }

    @Override
    public void lifeCycle() throws SuspendExecution {
        stepState();

    }
}
