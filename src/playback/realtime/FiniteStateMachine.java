package playback.realtime;

import components.State;
import components.Transition;
import exceptions.DeadlockException;
import util.Context;

import java.util.List;

public class FiniteStateMachine <E, C>{
    private volatile State<E, C> currentState;
    private volatile Context<C> context;
    private State<E, C> initialState;
    private final List<State<E, C>> states;
    private final List<Transition<E, C>> transitions;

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

    public void setContext(C context) {
        this.context = new Context<>(context);
    }

    public void start(){
        if( initialState == null || initialState!=currentState){
            throw new IllegalStateException("Cannot start state with initial state");
        }
        action();
    }

    private void action(){
        if( currentState.getEntryAction()!=null){
            currentState.getEntryAction().apply(context);
        }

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

        action();
    }

}
