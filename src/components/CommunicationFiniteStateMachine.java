package components;

import builder.AbstractFSMBuilder;
import builder.FiniteStateMachineBuilder;
import util.CommunicationType;
import util.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class CommunicationFiniteStateMachine<E, C> extends AbstractFSM<E,C> {
    private String name;
    private Map<State<E,C>,Transition<E,C>> transitionsMap;
    private Map<Transition<E,C>, Channel<Object>> channels;
    private CommunicationType communicationPriority = CommunicationType.RECEIVE;

    public CommunicationFiniteStateMachine(State<E, C> initialState,
                                           Map<String,State<E, C>> stateMap,
                                           List<Transition<E, C>> transitions,
                                           Context<C> context,
                                           Map<Transition<E,C>, Channel<Object>> channels) {
        super(initialState, stateMap, transitions,context);
        this.channels = channels;
    }

    public void setCommunicationPriority(CommunicationType communicationPriority) {
        this.communicationPriority = communicationPriority;
    }

    public CommunicationType getCommunicationPriority() {
        return communicationPriority;
    }
    //    public void start() {
//        if(running.compareAndSet(false,true)){
//            executor.submit(this);
//        }
//    }
//
//    public void stop(){
//        if(running.compareAndSet(true,false)){
//            executor.shutdownNow();
//        }
//    }

//    public String info(){
//        return fsm.toString();
//    }

}
