import builder.FiniteStateMachineBuilder;
import components.Channel;
import components.Transition;
import playback.realtime.CommunicationFiniteStateMachine;
import playback.realtime.FiniteStateMachine;

enum Events1 {
    SEND_TO_FSM_2,
    RECEIVE_FROM_FSM_2,
    MOVE_HOME,
    GO_END
}

enum Events2 {
    RECEIVE_FROM_FSM_1,
    SEND_TO_FSM_1,
    MOVE_HOME,
    GO_END
}

class FSM1Context{
    int round = 0;

    public void incrementRound(){
        round++;
    }
}

class FSM2Context{
    int round = 0;

    public void incrementRound(){
        round++;
    }
}

class Request{
    int id;

    public Request(int id){
        this.id = id;
    }

    public int getId() {
        return id;
    }
}

class Response{
    int id;

    public Response(int id){
        this.id = id;
    }
}

public class CFSMExample {
    public static void main(String[] args) throws InterruptedException {

        Channel<Request> channel1 = new Channel<>("Channel1");
        Channel<Response> channel2 = new Channel<>("Channel2");

        FiniteStateMachineBuilder<Events1, FSM1Context> fsm1 = FiniteStateMachineBuilder.<Events1, FSM1Context>builder()
                .initialContext(new FSM1Context())
                .initialState("STATE_1")
                .entryAction(context->{
                    System.out.println("[FSM_1] В состоянии State_1");
                    return null;
                })
                .addTransition()
                        .onEvent(Events1.SEND_TO_FSM_2)
                        .to("STATE_2")
                        .sendTo(channel1, context->new Request(context.getData().round))
                    .endConfigure()
                .endStateConfigure()
                .state("STATE_2")
                .entryAction(context->{
                    System.out.println("[FSM_1] В состоянии State_2");
                    return null;
                })
                .addTransition()
                    .onEvent(Events1.RECEIVE_FROM_FSM_2)
                    .listenOn(channel2)
                    .to("STATE_3")
                .endConfigure()
                .endStateConfigure()
                .state("STATE_3")
                .entryAction(context->{
                    System.out.println("[FSM_1] В состоянии State_3");
                    return null;
                })
                .addTransition()
                    .onEvent(Events1.MOVE_HOME)
                .to("STATE_1")
                .withAction(context->{
                    Response res = (Response) context.getPayload();
                    System.out.println("[FSM_1] " + res.id);
                    System.out.println("[FSM_1] " + context.getEventSequence() );
                    context.getData().incrementRound();
                    context.resetSequence();
                })
                .withDelay(5000)
                .endConfigure()
                .endStateConfigure();

        FiniteStateMachineBuilder<Events2, FSM2Context> fsm2 = FiniteStateMachineBuilder.<Events2, FSM2Context>builder()
                .initialContext(new FSM2Context())
                .initialState("STATE_1")
                .entryAction(context->{
                    System.out.println("[FSM_2] В состоянии State_1");
                    return null;
                })
                .addTransition()
                .onEvent(Events2.RECEIVE_FROM_FSM_1)
                .to("STATE_2")
                .listenOn(channel1)
                .endConfigure()
                .endStateConfigure()
                .state("STATE_2")
                .entryAction(context->{
                    System.out.println("[FSM_2] В состоянии State_2");
                    return null;
                })
                .addTransition()
                    .onEvent(Events2.SEND_TO_FSM_1)
                    .sendTo(channel2, context->new Response(context.getData().round))
                    .to("STATE_3")
                .endConfigure()
                .endStateConfigure()
                .state("STATE_3")
                .entryAction(context->{
                    System.out.println("[FSM_2] В состоянии State_3");
                    return null;
                })
                .addTransition()
                    .onEvent(Events2.MOVE_HOME)
                    .to("STATE_1")
                    .withAction(context->{
                        System.out.println("class " + context.getPayload().getClass().getName() );
                        Request req = (Request) context.getPayload();
                        System.out.println("[FSM_2] Data " + req.getId());
                        System.out.println("[FSM_2] Sequency " + context.getEventSequence());
                        context.getData().incrementRound();
                        context.resetSequence();
                    })
                .withDelay(5000)
                .endConfigure()
                .endStateConfigure();

        CommunicationFiniteStateMachine<Events1, FSM1Context> cfsm1 = new CommunicationFiniteStateMachine<>(fsm1,"Name 1");
        CommunicationFiniteStateMachine<Events2, FSM2Context> cfsm2 = new CommunicationFiniteStateMachine<>(fsm2, "Name 2");

        cfsm1.start();
        cfsm2.start();

        Thread.sleep(5000);

        System.out.println(channel2.getQueue().size());
    }


}
