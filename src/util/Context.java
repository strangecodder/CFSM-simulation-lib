package util;

public class Context <C>{
    private C data;
    private Object payload;

    public Context(C data){
        this.data = data;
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
