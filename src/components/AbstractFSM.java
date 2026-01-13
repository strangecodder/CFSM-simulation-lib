package components;

import java.util.List;
import java.util.Map;

public abstract class AbstractFSM<E,C> {
    protected String name;
    protected State<E, C> initialState;
    protected Map<String, State<E,C>> stateMap;
    protected List<Transition<E,C>> transitions;

    public AbstractFSM(State<E, C> initialState,
                       Map<String, State<E,C>> stateMap,
                       List<Transition<E, C>> transitions) {
        this.initialState = initialState;
        this.stateMap = stateMap;
        this.transitions = transitions;
    }


}
