package components;

import util.Context;
import util.Event;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Transition <E, C>{
    private final State<E, C> toState;
    // todo: подумать над этим
    // private final State<E, C> fromState;
    // private final Function<Context<C>, Event<E>> entryAction;
    private final E event;
    private final Consumer<Context<C>> action;
    private final Predicate<Context<C>> condition;

    public  Transition(State<E, C> toState, Consumer<Context<C>> action,Predicate<Context<C>> condition, E event) {
        this.toState = toState;
        this.action = action;
        this.condition = condition;
        this.event = event;
    }

    public Consumer<Context<C>> getAction() {
        return action;
    }
}
