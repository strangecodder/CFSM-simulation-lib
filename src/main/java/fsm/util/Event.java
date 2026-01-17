package fsm.util;

public class Event<E> {
    private final E event;

    public Event(E event){
        this.event = event;
    }

    public E getEvent(){
        return event;
    }

}
