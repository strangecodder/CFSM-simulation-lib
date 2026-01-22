package fsm.builder;

import fsm.api.Transition;
import fsm.core.Delay;

public abstract class AbstractTransitionBuilder<E,C,Root extends AbstractFSMBuilder<E,C,? extends Transition<E>>> {
    protected String sourceStateName;
    protected String destinationStateName;
    protected E event;
    protected Delay delay;
    protected StateBuilder<E,C,Root,?> parentStateBuilder;
    protected Root root;

    protected AbstractTransitionBuilder(String sourceStateName,StateBuilder<E,C,Root,?> parentStateBuilder,Root root) {
        this.sourceStateName = sourceStateName;
        this.parentStateBuilder = parentStateBuilder;
        this.root = root;
    }

    protected AbstractTransitionBuilder(String sourceStateName,Root root) {
        this.sourceStateName = sourceStateName;
        this.root = root;
    }

    protected void setParentStateBuilder(StateBuilder<E,C,Root,?> parentStateBuilder) {
        this.parentStateBuilder = parentStateBuilder;
    }

    abstract void reset();

}
