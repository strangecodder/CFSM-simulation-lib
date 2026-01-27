package fsm.core;

import fsm.api.Channel;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ChannelImpl<P> implements Channel<P> {
    private final BlockingQueue<P> queue = new LinkedBlockingQueue<>();

    @Override
    @SuppressWarnings("unchecked")
    public void send(Object payload){
        P event = (P) payload;
        queue.add( event );
    }

    @Override
    public P poll(){
        return queue.poll();
    }

    @Override
    public BlockingQueue<P> getQueue() {
        return queue;
    }
}
