package fsm.core;

import fsm.api.State;
import fsm.api.Transition;

import java.util.List;
import java.util.Map;

public class FiniteStateMachineImpl<E, C> extends AbstractFSM<E, C>{
    private List<Transition<E>> transitions;

    public FiniteStateMachineImpl(State<E, C> initialStateImpl,
                                  Map<String, State<E, C>> stateMap,
                                  List<Transition<E>> transitions,
                                  Context<C,E> context) {
        super(initialStateImpl, stateMap, context);
        this.transitions = transitions;
    }

    public void setName(String name) {
        super.name = name;
    }

    public List<Transition<E>> getTransitions(String stateName) {
        return transitions.stream().filter(tr->tr.getSourceStateName().equals(name)).toList();
    }

    public String info(){
        return "Finite State Machine info \n"
                +"States: " + stateMap.keySet().toString() +"\n"
                +"Transitions: " + transitions.toString();

    }
}
