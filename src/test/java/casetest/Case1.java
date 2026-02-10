package casetest;

/*  */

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

enum Events12{
    REQ,
    ACK,
    SEND_TO_FSM_2,
    RECEIVE_FROM_FSM_2,
}

enum Events21{
    ALARM,
    DONE,
    SEND_TO_FSM_1,
    RECEIVE_FROM_FSM_2,
}

class Context1{}

class Context2{}

public class Case1 {
    private static void testCase1(){
        ModelRunner modelRunner = new ModelRunner("Model runner name",true,false);

        Experiment experiment = new Experiment("Experiment of test model",false);

        modelRunner.connectToExperiment(experiment);
        modelRunner.setStartDateTime(new Timestamp(System.currentTimeMillis()));
        Channel<Events12> channel1 = new ChannelImpl<>();
        Channel<Events21> channel2 = new ChannelImpl<>();

        CommunicationFiniteStateMachineImpl<Events21, Context1> cfsm1 = CommunicationFSMBuilder.<Events21, Context1>builder()
                .initialState("Ready")
                .addTransition()
                .to("Wait")
                .sendTo(channel1, Events12.REQ)
                .onEvent(Events21.SEND_TO_FSM_1)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .addTransition()
                .to("Register")
                .listenOn(channel2)
                .withDelay(5, TimeUnit.MINUTES)
                .onEvent(Events21.DONE)
                .endConfigure()
                .buildState()
                .state("Wait")
                .addTransition()
                .to("Ready")
                .listenOn(channel2)
                .withDelay(5, TimeUnit.MINUTES)
                .onEvent(Events21.DONE)
                .endConfigure()
                .buildState()
                .state("Register")
                .addTransition()
                .to("Ready")
                .sendTo(channel1, Events12.ACK)
                .onEvent(Events21.SEND_TO_FSM_1)
                .endConfigure()
                .buildState()
                .build();

        CommunicationFiniteStateMachineImpl<Events12, Context2> cfsm2 = CommunicationFSMBuilder.<Events12, Context2>builder()
                .initialState("Idle")
                .addTransition()
                .to("Service")
                .listenOn(channel1)
                .onEvent(Events12.REQ)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .state("Service")
                .addTransition()
                .to("Idle")
                .sendTo(channel2, Events21.DONE)
                .onEvent(Events12.SEND_TO_FSM_2)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .addTransition()
                .to("Fault")
                .sendTo(channel2, Events21.ALARM)
                .onEvent(Events12.SEND_TO_FSM_2)
                .withDelay(5, TimeUnit.MINUTES)
                .endConfigure()
                .buildState()
                .state("Fault")
                .addTransition()
                .to("Idle")
                .listenOn(channel1)
                .withDelay(5, TimeUnit.MINUTES)
                .onEvent(Events12.ACK)
                .endConfigure()
                .buildState()
                .build();

        modelRunner.scheduleProcess(cfsm1,new Context1(),"Process 1",new TimeSpan(1,TimeUnit.MILLISECONDS));
        modelRunner.scheduleProcess(cfsm2,new Context2(),"Process 2",new TimeSpan(4,TimeUnit.MILLISECONDS));

        experiment.stop(new TimeInstant(85, TimeUnit.HOURS)); // выставляем время завершения эксперемента
        experiment.setShowProgressBar(false); // не показывать програсс бар
        experiment.traceOff(new TimeInstant(0));
        experiment.setSilent(true);

        experiment.start(); // начало эксперемента

        experiment.finish(); // завершить эксперемент
        new XesLogger().createXesFile(modelRunner,"xe.xes");
    }

    public static void main(String[] args) {
        testCase1();
    }
}
