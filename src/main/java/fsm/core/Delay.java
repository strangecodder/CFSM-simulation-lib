package fsm.core;

public class Delay {
    private long delay;
    // todo: добавить единицы измерения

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
