package casetest;

import desmoj.core.simulator.Experiment;
import desmoj.core.simulator.TimeInstant;
import desmoj.core.simulator.TimeSpan;
import fsm.api.Channel;
import fsm.api.playback.modelling.ModelRunner;
import fsm.builder.CommunicationFSMBuilder;
import fsm.core.ChannelImpl;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.logger.XesLogger;

import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;

enum RequesterEvent {
    SEND_G12,
    RECEIVE_G21,
}

enum ResponderEvent {
    SEND_G21,
    RECEIVE_G12,
}

class Context21 {}

class Context22 {}

public class Case2 {
    public static void test(){
        Channel<Integer> channel1 = new ChannelImpl<>();
        Channel<Integer> channel2 = new ChannelImpl<>();

        CommunicationFiniteStateMachineImpl<RequesterEvent,Context21> requester = CommunicationFSMBuilder.<RequesterEvent,Context21>builder()
                .initialState("State_1")
                .addTransition()
                .to("State_2")
                .onEvent(RequesterEvent.SEND_G12)
                .sendTo(channel2,1)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .state("State_2")
                .addTransition()
                .to("State_1")
                .onEvent(RequesterEvent.RECEIVE_G21)
                .listenOn(channel1,2)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .build();

        CommunicationFiniteStateMachineImpl<ResponderEvent,Context22> responder = CommunicationFSMBuilder.<ResponderEvent,Context22>builder()
                .initialState("State_1")
                .addTransition()
                .to("State_2")
                .listenOn(channel2,1)
                .onEvent(ResponderEvent.RECEIVE_G12)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .state("State_2")
                .addTransition()
                .to("State_1")
                .onEvent(ResponderEvent.SEND_G21)
                .sendTo(channel1,2)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .build();

        ModelRunner modelRunner = new ModelRunner("Runner model example",true,false);

        Experiment experiment = new Experiment("Experiment", false);
        modelRunner.connectToExperiment(experiment);
        modelRunner.setStartDateTime(new Timestamp(System.currentTimeMillis()));

        modelRunner.scheduleProcess(requester,new Context21(),"Process 1",new TimeSpan(1, TimeUnit.MILLISECONDS));
        modelRunner.scheduleProcess(responder,new Context22(),"Process 2",new TimeSpan(3, TimeUnit.MILLISECONDS));


        experiment.stop(new TimeInstant(50,TimeUnit.MINUTES));
        experiment.setShowProgressBar(false);
        experiment.start();
        experiment.finish();

        new XesLogger().createXesFile(modelRunner,"xesNew.xes");
    }

    public static void main(String[] args) {
        test();
    }
}
