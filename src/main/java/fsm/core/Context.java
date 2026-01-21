package fsm.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class Context <C,E>{
    private C data;
    // todo: последовательность действий
    private Queue<E> eventSequency;
    private E currentEvent;
    private Object payload;

    private final List<E> recordSequence = new ArrayList<>();

    public Context(C data) {
        this.data = data;
    }

    public Context(C data, Queue<E> eventSequency) {
        this.data = data;
        this.eventSequency = eventSequency;
        currentEvent = eventSequency.poll();
    }

    public void stepSequency() {
        if( eventSequency.isEmpty() ){
            currentEvent = null;
            return;
        }
        currentEvent = eventSequency.poll();
    }

    public void recordSequence(E event) {
        recordSequence.add(event);
    }

    public List<E> getRecordSequence() {
        return recordSequence;
    }

    public String getStringRecordSequence() {
        return recordSequence.toString();
    }

    public E getCurrentEvent() {
        return currentEvent;
    }

    public String getEventSequence(){
        return  eventSequency.toString();
    }

    public C getData() {
        return data;
    }

    public Object getPayload() {
        return payload;
    }

    public void setData(C data) {
        this.data = data;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }
}
