package fsm.api;

import fsm.core.Context;

import java.util.function.Consumer;

public interface State <E,C>{
    String getStateName();

    Consumer<Context<C,E>> getEntryAction();

    boolean isEndState();
}
