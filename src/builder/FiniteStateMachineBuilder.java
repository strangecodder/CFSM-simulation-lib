package builder;

import components.Channel;
import components.Message;
import playback.realtime.FiniteStateMachine;
import components.State;
import components.Transition;
import util.CommunicationType;
import util.Context;
import util.Delay;
import util.Event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class FiniteStateMachineBuilder <E, C> {
    private String initialStateName;
    private final List<Transition<E, C>> transitions = new ArrayList<>();
    private final List<State<E, C>> states = new ArrayList<>();

    private final List<StateBuilder> stateBuilders = new ArrayList<>();

    private final Map<String, State<E, C>> stateMap = new HashMap<>();
    private final Map<Transition<E, C>, Channel<Object>> channelMap = new ConcurrentHashMap<>();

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

            State<E, C> state = stateMap.get(sb.name);

            state.setTransitions(transitions);
        }

        FiniteStateMachine<E,C> finiteStateMachine = new FiniteStateMachine<>(stateMap.get(initialStateName), states, transitions, context);
        finiteStateMachine.setChannelMap(channelMap);

        return finiteStateMachine;
    }

    public Map<Transition<E,C>, Channel<Object>> getChannelMap() {
        return channelMap;
    }

    //todo: в методе build будет связываться это всё

    public class TransitionBuilder{
        private E event;
        private String destinationStateName;
        private Delay delay;
        // канал для прослушивания
        private Channel<?> channel;
        private CommunicationType communicationType;
        private Consumer<Context<C>> action;
        private Predicate<Context<C>> condition;
        private final StateBuilder parentBuilder;
        private Function<Context<C>, Object> sendAction;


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

        public TransitionBuilder sendTo(Channel<?> channel, Function<Context<C>, Object> action){
            this.channel = channel;

            // а нужно ли?
            if( condition!=null ){
                throw new RuntimeException("condition already set");
            }

            sendAction = action;

            communicationType = CommunicationType.SEND;
            return this;
        }

        public TransitionBuilder listenOn(Channel<?> channel){
            this.channel = channel;

            if( action!=null ){
                throw new RuntimeException("action already set");
            }

            if( condition!=null ){
                throw new RuntimeException("condition already set");
            }

            action = context -> {
                if( !channel.getQueue().isEmpty() ){
                    Message<Object> payload = (Message<Object>) channel.poll();
                    context.setPayload(payload.payload());
                }else {
                    context.setPayload(null);
                }
            };

            communicationType = CommunicationType.RECEIVE;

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

        public Transition<E, C> buildTransition(State<E, C> destinationState){
            Transition<E, C> transition = new Transition<>(destinationState, action, condition, event, delay);
            transition.setChannel(channel);
            transition.setCommunicationType(communicationType);
            transition.setSendAction(sendAction);
            return transition;
        }
    }

    public class StateBuilder{
        private final String name;
        private Function<Context<C>, Event<E>> entryAction;
        private Consumer<Context<C>> endStateAction;
        private final List<Transition<E, C>> transitions = new ArrayList<>();
        private final List<TransitionBuilder> transitionBuilders = new ArrayList<>();
        private final FiniteStateMachineBuilder<E, C> parentBuilder;

        private boolean endState = false;
        //private boolean communicationState = false;
        private Channel<Object> channel;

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


                Transition<E, C> transition = transitionBuilder.buildTransition(state);

                transitions.add(transition);

                if( transition.getCommunicationType()!=null){
                    channelMap.put(transition, (Channel<Object>) transition.getChannel());
                }
            }
            return transitions;
        }
    }

}
