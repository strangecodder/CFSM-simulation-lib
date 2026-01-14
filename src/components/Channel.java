package components;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class Channel <P>{
    private String name;
    private final BlockingQueue<Message<P>> queue = new LinkedBlockingQueue<>();

    public void send(P payload){
        queue.add(new Message<>(payload));
    }

//    public void send(Message<P> message){
//        queue.add(message);
//    }

    public Channel(String name) {
        this.name = name;
    }

    public Message<P> poll(){
        return queue.poll();
    }

    // todo: подумать
    public Message<P> poll(long timeout, TimeUnit unit) throws InterruptedException {
        return queue.poll(timeout, unit);
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public BlockingQueue<Message<P>> getQueue() {
        return queue;
    }
}
