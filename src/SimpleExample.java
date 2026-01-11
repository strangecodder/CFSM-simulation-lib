import builder.FiniteStateMachineBuilder;
import playback.realtime.FiniteStateMachine;

import java.util.ArrayList;
import java.util.List;

enum Events{
    EVENT_1,
    EVENT_2,
    EVENT_3,
    EVENT_4,
}

class CustomContext{
    private int counter;

    public CustomContext(int counter){
        this.counter = counter;
    }

    public int getCounter(){
        return counter;
    }

    public void setCounter(int counter){
        this.counter = counter;
    }
}

public class SimpleExample {

    public static void main(String[] args) {

        List<Object> eventList = new ArrayList<>();

        FiniteStateMachine<Events, CustomContext> fsm = FiniteStateMachineBuilder.<Events, CustomContext>builder()
                .initialContext( new CustomContext(2) )
                .initialState("STATE_1")
                    .entryAction(context->{
                        System.out.println("В состоянии STATE_1");
                        return null;
                    })
                    .addTransition()
                        .onEvent(Events.EVENT_1)
                        .to("STATE_2")
                        .withAction(context->{
                            System.out.println("В переходе события EVENT_1");
                        })
                        .onCondition(context->{
                            return context.getData().getCounter() != 0;
                        })
                        //.withDelay(4000)
                        .endConfigure()
                    .addTransition()
                        .onEvent(Events.EVENT_4)
                        .to("STATE_4")
                        .withAction(context->{
                            System.out.println("В переходе события EVENT_4");
                        })
                        .onCondition(context->{
                            return context.getData().getCounter() == 0;
                        })
                        .withDelay(3000)
                        .endConfigure()
                .endStateConfigure()
                .state("STATE_2")
                    .entryAction(context->{
                        System.out.println("В состоянии STATE_2");
                        return null;
                    })
                    .addTransition()
                        .onEvent(Events.EVENT_2)
                        .to("STATE_3")
                        .withAction(context->{
                            System.out.println("В переходе события EVENT_2");
                        })
                        //.withDelay(5000)
                        .endConfigure()
                .endStateConfigure()
                .state("STATE_3")
                    .entryAction(context->{
                        System.out.println("В состоянии STATE_3");
                        System.out.println("Счётчик " + context.getData().getCounter());
                        context.getData().setCounter(context.getData().getCounter()-1);
                        return null;
                    })
                    .addTransition()
                        .onEvent(Events.EVENT_3)
                        .to("STATE_1")
                        .withAction(context->{
                            //System.out.println(context.getEventSequence().toString());
                            System.out.println("В переходе события EVENT_3");
                        })
                    .endConfigure()
                .endStateConfigure()
                .state("STATE_4")
                .entryAction(context ->{
                    System.out.println("Final state!");
                    return null;
                })
                .endState(context->{
                    eventList.add(context.getEventSequence());
                })
                .endStateConfigure()
                .build();

        fsm.start();
        System.out.println(eventList.toString());
    }

}
