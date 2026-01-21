package fsm.core;

public class Delay {
    private final long delay;

    public Delay(long delay){
        if(delay < 0 ){
            throw new IllegalArgumentException("Delay time cannot be negative");
        }
        this.delay = delay;
    }

    public long getDelayValue() {
        return delay;
    }
}
