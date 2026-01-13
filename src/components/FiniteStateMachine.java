package components;

import exceptions.DeadlockException;
import util.CommunicationType;
import util.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FiniteStateMachine <E, C> extends AbstractFSM<E, C> {
    public FiniteStateMachine(State<E, C> initialState,
                              Map<String,State<E, C>> stateMap,
                              List<Transition<E, C>> transitions) {
        super(initialState, stateMap, transitions);
    }

    public void setName(String name) {
        super.name = name;
    }

    public String info(){
        return "Finite State Machine info \n"
                +"States: " + stateMap.keySet().toString() +"\n"
                +"Transitions: " + transitions.toString();

    }
}
