package fsm.api;

import java.util.concurrent.BlockingQueue;

public interface Channel<P> {
    String getName();

    void send(Object payload);

    P poll();

    BlockingQueue<P> getQueue();

}
