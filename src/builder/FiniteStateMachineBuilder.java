package builder;

import playback.realtime.FiniteStateMachine;
import components.State;
import components.Transition;
import util.Context;
import util.Delay;
import util.Event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class FiniteStateMachineBuilder <E, C>{
    private String initialStateName;
    private List<Transition<E, C>> transitions = new ArrayList<>();
    private List<State<E, C>> states = new ArrayList<>();

    private List<StateBuilder> stateBuilders = new ArrayList<>();

    private Map<String, State<E, C>> stateMap = new HashMap<>();
    private C context;

    public static <E, C> FiniteStateMachineBuilder<E, C> builder(){
        return new FiniteStateMachineBuilder<>();
    }

    public StateBuilder initialState(String stateName){
        initialStateName = stateName;
        return new StateBuilder(stateName, this);
    }

    public FiniteStateMachineBuilder<E, C> initialContext(C context){
        this.context = context;
        return this;
    }

    public StateBuilder state(String name){
        return new StateBuilder(name, this);
    }

    //todo: пустые состояния без переходов
    // подом дополнить переходами

    public void addStateBuilder(StateBuilder stateBuilder1){

        if(stateBuilders.contains(stateBuilder1)){
            // todo: ошибка
        }

        stateBuilders.add(stateBuilder1);
    }

    public FiniteStateMachine<E, C> build(){
        for(StateBuilder sb : stateBuilders){
            State<E, C> state = sb.build();
            states.add(state);

            // а если уже есть?
            stateMap.put(state.getStateName(), state);
        }

        for(StateBuilder sb : stateBuilders){
            List<Transition<E, C>>  transitions = sb.buildTransitions(stateMap);
            stateMap.get(sb.name).setTransitions(transitions);
        }

        return new FiniteStateMachine<>(stateMap.get(initialStateName), states, transitions, context);
    }

    //todo: в методе build будет связываться это всё

    public class TransitionBuilder{
        private E  event;
        private String destinationStateName;
        private Delay delay;
        private Consumer<Context<C>> action;
        private Predicate<Context<C>> condition;
        private final StateBuilder parentBuilder;

        public TransitionBuilder(StateBuilder parentBuilder){
            this.parentBuilder = parentBuilder;
        }

        public TransitionBuilder onEvent(E event){
            this.event = event;
            return this;
        }

        public TransitionBuilder onCondition(Predicate<Context<C>> condition){
            this.condition = condition;
            return this;
        }

        public TransitionBuilder withAction(Consumer<Context<C>> action){
            this.action = action;
            return this;
        }

        public TransitionBuilder withDelay(long delay){
            this.delay = new Delay(delay);
            return this;
        }

        public TransitionBuilder to(String stateName){
            destinationStateName = stateName;
            return this;
        }

        public StateBuilder endConfigure(){
            parentBuilder.addTransitionBuilder(this);
            return parentBuilder;
        }

        private String getDestinationStateName(){
            return destinationStateName;
        }

        public Transition<E, C> build(State<E, C> destinationState){
            return new Transition<E, C>(destinationState, action, condition, event, delay);
        }
    }

    public class StateBuilder{
        private String name;
        private Function<Context<C>, Event<E>> entryAction;
        private Consumer<Context<C>> endStateAction;
        private List<Transition<E, C>> transitions = new ArrayList<>();
        private List<TransitionBuilder> transitionBuilders = new ArrayList<>();
        private FiniteStateMachineBuilder<E, C> parentBuilder;
        private boolean endState = false;

        public StateBuilder(String name, FiniteStateMachineBuilder<E, C> parentBuilder){
            this.name = name;
            this.parentBuilder = parentBuilder;
        }

        public StateBuilder entryAction(Function<Context<C>, Event<E>> entryAction){
            this.entryAction = entryAction;

            if(entryAction == null){
                throw new RuntimeException("entryAction is null");
            }

            return this;
        }

        public StateBuilder endState(){
            this.endState = true;
            return this;
        }

        // метод для отправки сигнала вне автомата
        public StateBuilder endState(Consumer<Context<C>> action){
            this.endState = true;
            endStateAction = action;
            return this;
        }

        public TransitionBuilder addTransition(){
            return new TransitionBuilder(this);
        }

        public FiniteStateMachineBuilder<E, C> endStateConfigure(){
            parentBuilder.addStateBuilder(this);
            return parentBuilder;
        }

        public void addTransitionBuilder(TransitionBuilder transitionBuilder){
            transitionBuilders.add(transitionBuilder);
        }

        public State<E, C> build(){
            return new State<>(name, entryAction, endState, endStateAction);
        }

        public List<Transition<E, C>> buildTransitions(Map<String, State<E, C>> stateMap){
            for (TransitionBuilder transitionBuilder : transitionBuilders){
                State<E, C> state = null;
                if(stateMap.containsKey(transitionBuilder.getDestinationStateName())){
                    state = stateMap.get(transitionBuilder.getDestinationStateName());
                    if( state == null ){
                        // exception
                    }
                }else {
                    // exception
                }

                transitions.add(transitionBuilder.build( state ));
            }
            return transitions;
        }
    }

}
