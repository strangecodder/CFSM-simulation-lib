package playback.realtime;

import components.*;
import exceptions.DeadlockException;
import util.CommunicationType;
import util.Context;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class CFSMRunner<E,C> implements Runnable {
    private CommunicationFiniteStateMachine<E,C> cfsm;
    private volatile State<E,C> currentState;
    private long stepValue = 50;
    private AtomicBoolean isRunning = new AtomicBoolean(false);
    private Context<C> context;
    private ExecutorService executor;

    public CFSMRunner(CommunicationFiniteStateMachine<E,C> cfsm,  C context) {
        this.cfsm = cfsm;
        this.context = new Context<>(context);
        currentState = cfsm.getInitialState();
        executor = Executors.newSingleThreadExecutor();
    }

    public void setStepValue(long stepValue) {
        this.stepValue = stepValue;
    }

    public void start() {
        if (isRunning.compareAndSet(false, true)) {
            executor.submit(this);
        }
    }

    public void stop() {
        if (isRunning.compareAndSet(true, false)) {
            executor.shutdown();
        }
    }

    private void stepState() {

        if (currentState.isEndState()) {
            stop();
            return;
        }


        List<Transition<E, C>> transitions = cfsm.getTransitions(currentState.getStateName());

        if (transitions.isEmpty()) {
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<Transition<E, C>> communicationTransitions = transitions.stream()
                .filter(t -> t.getChannel() != null)
                .toList();
        Transition<E, C> transition = null;

        if (!communicationTransitions.isEmpty()) {
            List<Transition<E, C>> priorityTransition = communicationTransitions.stream()
                    .filter(t -> t.getCommunicationType() == cfsm.getCommunicationPriority())
                    .toList();

            if (!priorityTransition.isEmpty()) {
                transition = priorityTransition.get(0);
            } else {
                transition = communicationTransitions.get(0);
            }

            transitionAction(transition, priority);

//        Transition<E, C> transition = availableTransitions.get(0);
//
//        if (transition.getAction() != null) {
//            transition.getAction().accept(context);
//        }
//
//        if( transition.getDelay() != null ){
//            try {
//                Thread.sleep( transition.getDelay().getDelayValue() );
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//        }
//
//        context.addAction( transition.getEvent() );
//        currentState = cfsm.getStateMap().get( transition.getDestinationState() );
//
//        if( currentState.getEntryAction() != null ){
//            currentState.getEntryAction().accept(context);
//        }

        }
    }

    private void transitionAction(Transition<E, C> transition, CommunicationType priority){

        //transition.getAction().accept(context);

        if( transition.getCommunicationType().equals(CommunicationType.RECEIVE) ){
            //transition.getAction().accept(context);

            if(!transition.getChannel().getQueue().isEmpty()){

            }

//            if( context.getPayload() == null && !context.getPayload().equals(transition.getEvent())){
//                context.setPayload(null);
//                return;
//            }

        }else if( transition.getCommunicationType().equals(CommunicationType.SEND) ){
            //todo: отсылка
            Object payload = null;
            try {
                payload = transition.getSendAction().apply(context);
                transition.getChannel().send( payload );
            }catch (Exception e){
                e.printStackTrace();
                throw new RuntimeException();
            }



        }

        if( transition.getDelay() != null ){
            // todo: подумать над try catch
            try {
                Thread.sleep(transition.getDelay().getDelayValue());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        context.addAction(transition.getEvent());
        currentState = transition.getDestinationState();
    }

    //    public void actionStage(CommunicationType priority){
//
//        if( currentState.getEntryAction()!=null ){
//            currentState.getEntryAction().apply(context);
//        }
//
//        if( currentState.isEndState() ){
//            return;
//        }
//
//        List<Transition<E, C>> transitions = currentState.getTransitions();
//
//        if( transitions.isEmpty() ){
//            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
//        }
//
//        List<Transition<E, C>> communicationTransitions = transitions.stream()
//                .filter(t -> t.getCommunicationType()!=null )
//                .toList();
//        Transition<E, C> transition = null;
//
//        if( !communicationTransitions.isEmpty() ){
//            List<Transition<E, C>> priorityTransition = communicationTransitions.stream()
//                    .filter(t -> t.getCommunicationType() == priority)
//                    .toList();
//
//            if( !priorityTransition.isEmpty() ){
//                transition = priorityTransition.get(0);
//            }else {
//                transition = communicationTransitions.get(0);
//            }
//
//            transitionAction(transition, priority);
//
//            return;
//        }
//
//        List<Transition<E, C>> availableTransitions = currentState.getTransitions().stream()
//                .filter(tr -> tr.getCondition() == null || tr.getCondition().test(context))
//                .toList();
//
//        // todo: учесть возможность прослушки канала
//        if(availableTransitions.isEmpty() ){
//            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
//        }
//
//        //todo: недетерминированный тоже exception выкинуть
//        //todo: посмотреть про блок схему Томпсона
//        if( availableTransitions.size() > 1 ){
//            return;
//        }
//
//        transition= availableTransitions.get(0);
//
//        transitionAction(transition);
//    }
//
//    private void transitionAction(Transition<E, C> transition){
//        if( transition.getAction()!=null){
//            try {
//                transition.getAction().accept(context);
//            }catch (Exception e){
//                e.printStackTrace();
//                throw new RuntimeException();
//            }
//        }
//
//        if( transition.getDelay() != null ){
//            try {
//                Thread.sleep( transition.getDelay().getDelayValue() );
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//        }
//
//        context.addAction( transition.getEvent() );
//        currentState = transition.getDestinationState();
//    }
//
//    private void transitionAction(Transition<E, C> transition, CommunicationType priority){
//
//        //transition.getAction().accept(context);
//
//        if( transition.getCommunicationType().equals(CommunicationType.RECEIVE) ){
//            transition.getAction().accept(context);
//            if( context.getPayload() == null ){
//                return;
//            }
//            //return;
//        }else if( transition.getCommunicationType().equals(CommunicationType.SEND) ){
//
//            //todo: отсылка
//            Object payload = null;
//            try {
//                payload = transition.getSendAction().apply(context);
//            }catch (Exception e){
//                e.printStackTrace();
//                throw new RuntimeException();
//            }
//
//            channelMap.get(transition).send( payload );
//        }
//
//        if( transition.getDelay() != null ){
//            // todo: подумать над try catch
//            try {
//                Thread.sleep(transition.getDelay().getDelayValue());
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//        }
//
//        context.addAction(transition.getEvent());
//        currentState = transition.getDestinationState();
//    }

    @Override
    public void run() {
        while (isRunning.get() && !Thread.currentThread().isInterrupted()) {
            try {
                stepState();
                Thread.sleep(stepValue);
            }catch (InterruptedException e){
                e.printStackTrace();
                Thread.currentThread().interrupt();
            }
        }
    }
}
