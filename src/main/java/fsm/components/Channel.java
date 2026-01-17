package fsm.components;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class Channel <P>{
    private String name;
    //private final BlockingQueue<Message<P>> queue = new LinkedBlockingQueue<>();
    private final BlockingQueue<Object> queue = new LinkedBlockingQueue<>();

    public void send(Object payload){
        queue.add( payload );
    }

//    public void send(Message<P> message){
//        queue.add(message);
//    }

    public Channel(String name) {
        this.name = name;
    }

    public Object poll(){
        return queue.poll();
    }

    // todo: подумать
//    public Message<P> poll(long timeout, TimeUnit unit) throws InterruptedException {
//        return queue.poll(timeout, unit);
//    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public BlockingQueue<Object> getQueue() {
        return queue;
    }
}
