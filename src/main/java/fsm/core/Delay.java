package fsm.core;

import java.util.concurrent.TimeUnit;

public class Delay {
    private final long delay;
    private TimeUnit timeUnit;

    public Delay(long delay){
        if(delay < 0 ){
            throw new IllegalArgumentException("Delay time cannot be negative");
        }
        this.delay = delay;
    }

    public Delay(long delay, TimeUnit timeUnit){
        if(delay < 0 ){
            throw new IllegalArgumentException("Delay time cannot be negative");
        }
        this.delay = delay;
        this.timeUnit = timeUnit;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    public long getDelayValue() {
        return delay;
    }
}
