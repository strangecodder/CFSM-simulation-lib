package playback.realtime;

import builder.FiniteStateMachineBuilder;
import components.Channel;
import components.Transition;
import util.CommunicationType;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class CommunicationFiniteStateMachine<E, C> implements Runnable{
    private final String name;
    private final FiniteStateMachine<E, C> fsm;
    private Map<Transition<E,C>, Channel<Object>> channels;
    private AtomicBoolean running = new AtomicBoolean(false);
    private CommunicationType communicationPriority = CommunicationType.RECEIVE;
    private ExecutorService executor;

    /* todo:
    *   1. мапа состояние -> канал (пока один)
    *   2. в state boolean channelListener
    *   3.
    * */

    public CommunicationFiniteStateMachine(FiniteStateMachineBuilder<E, C> builder,String name) {
        fsm = builder.build();
        this.name = name;
        fsm.setName(name);
        channels = builder.getChannelMap();
        executor = Executors.newSingleThreadExecutor(r ->  new Thread(r, name) );
    }

    public void setCommunicationPriority(CommunicationType communicationPriority) {
        this.communicationPriority = communicationPriority;
    }

    public void start() {
        if(running.compareAndSet(false,true)){
            executor.submit(this);
        }
    }

    public void stop(){
        if(running.compareAndSet(true,false)){
            executor.shutdownNow();
        }
    }

    public String info(){
        return fsm.toString();
    }

    @Override
    public void run() {

        while (running.get() && !Thread.currentThread().isInterrupted()) {
            fsm.actionStage(communicationPriority);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }


}
