package fsm.builder;

import fsm.api.Transition;
import fsm.core.StateImpl;
import fsm.core.Context;

import java.util.function.Consumer;

public class StateBuilder <E, C,Parent extends AbstractFSMBuilder<E,C,? extends Transition<E>>,Child extends AbstractTransitionBuilder<E,C,Parent>> extends AbstractStateBuilder<E,C,Parent,Child>{
    private boolean endState = false;

    public StateBuilder(String stateName, Parent parentBuilder,Child childBuilder) {
        super(stateName,parentBuilder,childBuilder);
        childBuilder.setParentStateBuilder(this);
    }

    public StateBuilder<E,C,Parent,Child> entryAction(Consumer<Context<C,E>> entryAction){

        if(entryAction == null){
            throw new RuntimeException("entryAction is null");
        }

        this.entryAction = entryAction;

        return this;
    }

    public StateBuilder<E,C,Parent,Child> endState(){
        endState = true;
        return this;
    }

    public Child addTransition(){
        return child;
    }

    public Parent buildState(){
        parent.addState(stateName, new StateImpl<>(stateName, entryAction, endState));
        return parent;
    }
}
