package fsm.exceptions;

public class DeadlockException extends RuntimeException {
    public DeadlockException(String processName, String stateName,Object expectedValue, Object actualValue) {
        super("Произошел deadlock:\nProcessName: " + processName + "\nState: "+ stateName
        +"\nExpected signal: " + expectedValue+"\nActual signal: "+actualValue);
    }
}
