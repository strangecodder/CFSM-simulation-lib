package fsm.util;

import java.util.ArrayList;
import java.util.List;

public class Context <C>{
    private C data;
    // todo: последовательность действий
    private List<Object> eventSequency;
    private Object payload;

    public Context(C data){
        this.data = data;
        this.eventSequency = new ArrayList<>();
    }

    public void addAction(Object action){
        eventSequency.add(action);
    }

    public String getEventSequence(){
        return  eventSequency.toString();
    }

    public void resetSequence(){
        eventSequency.clear();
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
