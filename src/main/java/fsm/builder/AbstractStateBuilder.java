package fsm.builder;

import fsm.api.Transition;
import fsm.core.Context;

import java.util.function.Consumer;

public abstract class AbstractStateBuilder<E, C,
        Parent extends AbstractFSMBuilder<E,C,? extends Transition<E>>,
        Child extends AbstractTransitionBuilder<E,C,Parent>> {

    protected final String stateName;
    protected Consumer<Context<C,E>> entryAction;
    protected Parent parent;
    protected Child child;
    protected boolean endState = false;

    public AbstractStateBuilder(String stateName,Parent parent,Child child) {
        this.stateName = stateName;
        this.parent = parent;
        this.child = child;
    }
}
