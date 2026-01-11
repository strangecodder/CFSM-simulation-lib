import builder.FiniteStateMachineBuilder;
import playback.realtime.FiniteStateMachine;
import util.Event;

enum ServerEvent {
    RECEIVE_REQUEST,
    DESERIALIZE_DONE,
    PROCESSING_DONE,
    SERIALIZE_DONE
}

enum StateEvent {
    RECEIVE_REQUEST,
    DESERIALIZE_DONE,
    PROCESSING_DONE,
}

class ClientContext {
    int currentRequestId = 0;

    public void incrementRequestId() { this.currentRequestId++; }
}

public class Example {
    public static void main(String[] args) {
        FiniteStateMachine<ServerEvent, ClientContext> fsm = FiniteStateMachineBuilder.<ServerEvent, ClientContext>builder()
                .initialState("Idle")
                    .entryAction(context -> {
                        System.out.println("Received request");
                        return new Event<>(ServerEvent.RECEIVE_REQUEST);
                    })
                    .addTransition()
                        .to("State_1")
                        .onEvent(ServerEvent.RECEIVE_REQUEST)
                        .onCondition(context ->{
                            return context.getData().currentRequestId == 1;
                        })
                        .withDelay(4000)
                    .endConfigure()
                .endStateConfigure()
                .build();


    }
}
