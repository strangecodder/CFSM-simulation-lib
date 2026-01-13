package playback.realtime;

import components.Channel;
import components.Message;
import components.State;
import components.Transition;
import exceptions.DeadlockException;
import util.CommunicationType;
import util.Context;

import java.util.List;
import java.util.Map;

public class FiniteStateMachine <E, C>{
    private String name;
    private volatile State<E, C> currentState;
    private volatile Context<C> context;
    private State<E, C> initialState;
    private final List<State<E, C>> states;
    private final List<Transition<E, C>> transitions;
    private Map<Transition<E,C>, Channel<Object>> channelMap;

    public void setName(String name) {
        this.name = name;
    }

    // todo: а нужно ли?
    public  FiniteStateMachine(State<E, C> initialState,
                               List<State<E, C>> states,
                               List<Transition<E, C>> transitions) {
        this.initialState = initialState;
        this.states = states;
        this.transitions = transitions;
        currentState = initialState;
    }

    public  FiniteStateMachine(State<E, C> initialState,
                               List<State<E, C>> states,
                               List<Transition<E, C>> transitions,
                               C context) {
        this.initialState = initialState;
        this.states = states;
        this.transitions = transitions;
        currentState = initialState;
        this.context = new Context<>(context);
    }

    public State<E, C> getCurrentState() {
        return currentState;
    }

    public void setContext(C context) {
        this.context = new Context<>(context);
    }

    public void setChannelMap(Map<Transition<E, C>, Channel<Object>> channelMap) {
        this.channelMap = channelMap;
    }

    public void start(){
        if( initialState == null || initialState!=currentState){
            throw new IllegalStateException("Cannot start state with initial state");
        }
        action();
    }

    void action(Object payload){
        context.setPayload(payload);
        // action();

        if( currentState.isEndState() ){
            if(currentState.getEndStateAction() != null ){
                currentState.getEndStateAction().accept(context);
            }
            return;
        }

        List<Transition<E, C>> availableTransitions = currentState.getTransitions().stream()
                .filter(tr -> tr.getCondition() == null || tr.getCondition().test(context))
                .toList();

        // todo: учесть возможность прослушки канала
        if(availableTransitions.isEmpty() ){
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        //todo: недетерминированный тоже exception выкинуть
        //todo: посмотреть про блок схему Томпсона
        if( availableTransitions.size() > 1 ){
            return;
        }

        Transition<E, C > transition= availableTransitions.get(0);

        if( transition.getAction()!=null){
            transition.getAction().accept(context);
        }

        if( transition.getDelay() != null ){
            try {
                Thread.sleep( transition.getDelay().getDelayValue() );
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        context.addAction(transition.getEvent());
        currentState = transition.getDestinationState();
    }

    public void setPayload(Object payload){
        context.setPayload(payload);
    }

    // todo: подумать так-же про run
    public void actionStage(CommunicationType priority){
        if( currentState.getEntryAction()!=null ){
            currentState.getEntryAction().apply(context);
        }

        if( currentState.isEndState() ){
            return;
        }

        if(currentState.getStateName().equals("STATE_3")){
            System.out.println("lol");
        }

        List<Transition<E, C>> transitions = currentState.getTransitions();

        if( transitions.isEmpty() ){
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        List<Transition<E, C>> communicationTransitions = transitions.stream()
                .filter(t -> t.getCommunicationType()!=null )
                .toList();
        Transition<E, C> transition = null;

        if( !communicationTransitions.isEmpty() ){
            List<Transition<E, C>> priorityTransition = communicationTransitions.stream()
                    .filter(t -> t.getCommunicationType() == priority)
                    .toList();

            if( !priorityTransition.isEmpty() ){
                transition = priorityTransition.get(0);
            }else {
                transition = communicationTransitions.get(0);
            }

            transitionAction(transition, priority);

            return;
        }

        List<Transition<E, C>> availableTransitions = currentState.getTransitions().stream()
                .filter(tr -> tr.getCondition() == null || tr.getCondition().test(context))
                .toList();

        // todo: учесть возможность прослушки канала
        if(availableTransitions.isEmpty() ){
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        //todo: недетерминированный тоже exception выкинуть
        //todo: посмотреть про блок схему Томпсона
        if( availableTransitions.size() > 1 ){
            return;
        }

        transition= availableTransitions.get(0);

        transitionAction(transition);
    }

    private void transitionAction(Transition<E, C> transition){
        if( transition.getAction()!=null){
            try {
                transition.getAction().accept(context);
            }catch (Exception e){
                e.printStackTrace();
                throw new RuntimeException();
            }
        }

        if( transition.getDelay() != null ){
            try {
                Thread.sleep( transition.getDelay().getDelayValue() );
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        context.addAction( transition.getEvent() );
        currentState = transition.getDestinationState();
    }

    private void transitionAction(Transition<E, C> transition, CommunicationType priority){

        //transition.getAction().accept(context);

        if( transition.getCommunicationType().equals(CommunicationType.RECEIVE) ){
            transition.getAction().accept(context);
            if( context.getPayload() == null ){
                return;
            }
            //return;
        }else if( transition.getCommunicationType().equals(CommunicationType.SEND) ){

            //todo: отсылка
            Object payload = null;
            try {
                payload = transition.getSendAction().apply(context);
            }catch (Exception e){
                e.printStackTrace();
                throw new RuntimeException();
            }

            channelMap.get(transition).send( payload );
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


    public void action(){
        if( currentState.getEntryAction()!=null ){
            currentState.getEntryAction().apply(context);
        }

        if( currentState.isEndState() ){
            return;
        }

        if( currentState.isListening() ){
            return;
        }

        List<Transition<E, C>> availableTransitions = currentState.getTransitions().stream()
                .filter(tr -> tr.getCondition() == null || tr.getCondition().test(context))
                .toList();

        // todo: учесть возможность прослушки канала
        if(availableTransitions.isEmpty() ){
            throw new DeadlockException("Произошёл deadlock в состоянии " + currentState.getStateName());
        }

        //todo: недетерминированный тоже exception выкинуть
        //todo: посмотреть про блок схему Томпсона
        if( availableTransitions.size() > 1 ){
            return;
        }

        Transition<E, C > transition= availableTransitions.get(0);

        if( transition.getAction()!=null){
            transition.getAction().accept(context);
        }

        if( transition.getDelay() != null ){
            try {
                Thread.sleep( transition.getDelay().getDelayValue() );
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        context.addAction(transition.getEvent());
        currentState = transition.getDestinationState();

        action();
    }

    public String info(){
        return "States " + states.toString() + "\n"
                + "Transitions " + transitions.toString() + "\n";
    }

}
