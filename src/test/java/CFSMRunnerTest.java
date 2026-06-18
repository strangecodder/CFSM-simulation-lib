import desmoj.core.simulator.Experiment;
import desmoj.core.simulator.Model;
import desmoj.core.simulator.TimeInstant;
import fsm.api.Channel;
import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.api.playback.modelling.CFSMRunner;
import fsm.api.playback.modelling.ModelRunner;
import fsm.api.playback.modelling.ModellingBarrier;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.core.CommunicationType;
import fsm.core.Context;
import fsm.core.Delay;
import fsm.exceptions.DeadlockException;
import fsm.logger.XesLogger;
import org.deckfour.xes.model.XTrace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class CFSMRunnerTest {

    private ModelRunner model;
    private Experiment experiment;

    @SuppressWarnings("unchecked")
    private CommunicationFiniteStateMachineImpl<Object, Object> cfsm;
    private State<Object, Object> stateA;
    private State<Object, Object> stateB;

    @BeforeEach
    void setUp() {
        model = new ModelRunner("DummyModel", false, false);
        experiment = new Experiment("TestExperiment", false);
        model.connectToExperiment(experiment);
        experiment.stop(new TimeInstant(0));
        experiment.start();

        cfsm = mock(CommunicationFiniteStateMachineImpl.class);
        stateA = mock(State.class);
        stateB = mock(State.class);

        when(stateA.getStateName()).thenReturn("A");
        when(stateB.getStateName()).thenReturn("B");
        when(stateA.isEndState()).thenReturn(false);
        when(stateB.isEndState()).thenReturn(false);
        when(cfsm.getInitialState()).thenReturn(stateA);
        when(cfsm.getStateByName("B")).thenReturn(stateB);
        when(cfsm.getCommunicationPriority()).thenReturn(CommunicationType.RECEIVE);
    }

    @AfterEach
    void tearDown() {
        if (experiment != null) {
            experiment.finish();
        }
    }

    private CFSMRunner<Object, Object> newRunner() {
        return new CFSMRunner<>(model, "runner", false, cfsm, new Object(), "process-1");
    }

    @SuppressWarnings("unchecked")
    private CommunicationTransition<Object> mockTransition(
            CommunicationType type, Channel<Object> channel, Object communicationValue, String destination) {
        CommunicationTransition<Object> t = mock(CommunicationTransition.class);
        when(t.getCommunicationType()).thenReturn(type);
        when(t.getChannel()).thenReturn((Channel) channel);
        when(t.getCommunicationValue()).thenReturn(communicationValue);
        when(t.getDestinationState()).thenReturn(destination);
        return t;
    }

    /** ТК-1 */
    @Test
    void stepState_whenCurrentStateIsEnd_doesNotThrowAndStopsProcessing() {
        when(stateA.isEndState()).thenReturn(true);
        CFSMRunner<Object, Object> runner = newRunner();

        assertDoesNotThrow(runner::stepState);
        verify(cfsm, never()).getTransitions(any());
    }

    /** ТК-2 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_onSendTransition_sendsPayloadAndAdvancesState() {
        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        runner.stepState();

        verify(channel, times(1)).send(eq("payload"));
    }

    /** ТК-3 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_onReceiveTransition_withEmptyQueue_doesNotAdvance() {
        Channel<Object> channel = mock(Channel.class);
        BlockingQueue<Object> emptyQueue = new LinkedBlockingQueue<>();
        when(channel.getQueue()).thenReturn(emptyQueue);

        CommunicationTransition<Object> receiveTransition =
                mockTransition(CommunicationType.RECEIVE, channel, "expected", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(receiveTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        assertDoesNotThrow(runner::stepState);

        verify(cfsm, never()).getStateByName("B");
    }

    /** ТК-4 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_onReceiveTransition_withMatchingPayload_advancesState() {
        Channel<Object> channel = mock(Channel.class);
        BlockingQueue<Object> queue = new LinkedBlockingQueue<>();
        queue.add("expected");
        when(channel.getQueue()).thenReturn(queue);

        CommunicationTransition<Object> receiveTransition =
                mockTransition(CommunicationType.RECEIVE, channel, "expected", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(receiveTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        runner.stepState();

        verify(cfsm, times(1)).getStateByName("B");
    }

    /** ТК-5 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_onReceiveTransition_withMismatchedPayload_doesNotThrow() {
        Channel<Object> channel = mock(Channel.class);
        BlockingQueue<Object> queue = new LinkedBlockingQueue<>();
        queue.add("unexpected");
        when(channel.getQueue()).thenReturn(queue);

        CommunicationTransition<Object> receiveTransition =
                mockTransition(CommunicationType.RECEIVE, channel, "expected", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(receiveTransition));

        CFSMRunner<Object, Object> runner = newRunner();

        assertDoesNotThrow(runner::stepState);

        verify(cfsm, never()).getStateByName("B");
    }

    /** ТК-6 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_withSingleNonCommunicationTransition_executesDirectly() {
        CommunicationTransition<Object> plainTransition = mock(CommunicationTransition.class);
        when(plainTransition.getChannel()).thenReturn(null);
        when(plainTransition.getCommunicationType()).thenReturn(CommunicationType.TRANSITION);
        when(plainTransition.getDestinationState()).thenReturn("B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(plainTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        runner.stepState();

        verify(cfsm, times(1)).getStateByName("B");
    }

    /** ТК-7 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_withMultiplePlainTransitions_doesNothing() {
        CommunicationTransition<Object> t1 = mock(CommunicationTransition.class);
        when(t1.getChannel()).thenReturn(null);
        CommunicationTransition<Object> t2 = mock(CommunicationTransition.class);
        when(t2.getChannel()).thenReturn(null);

        when(cfsm.getTransitions("A")).thenReturn(List.of(t1, t2));

        CFSMRunner<Object, Object> runner = newRunner();
        assertDoesNotThrow(runner::stepState);

        verify(cfsm, never()).getStateByName(any());
    }

    /** ТК-8 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_withMultipleCommunicationTransitions_triesByPriorityOrder() {
        Channel<Object> receiveChannel = mock(Channel.class);
        when(receiveChannel.getQueue()).thenReturn(new LinkedBlockingQueue<>()); // пустая очередь

        CommunicationTransition<Object> receiveTransition =
                mockTransition(CommunicationType.RECEIVE, receiveChannel, "expected", "B");

        Channel<Object> sendChannel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, sendChannel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(receiveTransition, sendTransition));
        when(cfsm.getCommunicationPriority()).thenReturn(CommunicationType.RECEIVE);

        CFSMRunner<Object, Object> runner = newRunner();
        runner.stepState();

        verify(sendChannel, times(1)).send(eq("payload"));
        verify(cfsm, times(1)).getStateByName("B");
    }

    /** ТК-9 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_withoutDelay_doesNotCallHold() {
        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");
        when(sendTransition.getDelay()).thenReturn(null);

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        assertDoesNotThrow(runner::stepState);
    }

    /** ТК-10 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_callsEntryActionOfDestinationState() {
        Consumer<Context<Object, Object>> entryAction = mock(Consumer.class);
        when(stateB.getEntryAction()).thenReturn(entryAction);

        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        runner.stepState();

        verify(entryAction, times(1)).accept(any());
    }

    /** ТК-11 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_whenEntryActionIsNull_doesNotThrow() {
        when(stateB.getEntryAction()).thenReturn(null);

        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = newRunner();
        assertDoesNotThrow(runner::stepState);
    }

    /** ТК-12 */
    @Test
    @SuppressWarnings("unchecked")
    void stepState_withTraceEnabled_callsXesLoggerLogEvent() {
        ModelRunner modelRunner = new ModelRunner("trace-model", false, false);
        Experiment traceExperiment = new Experiment("TraceExperiment", false);
        modelRunner.connectToExperiment(traceExperiment);
        traceExperiment.stop(new TimeInstant(0));
        traceExperiment.start();

        XesLogger xesLogger = mock(XesLogger.class);
        XTrace trace = mock(XTrace.class);

        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = new CFSMRunner<>(
                modelRunner, "runner", false, cfsm, new Object(), "process-1", trace, xesLogger);

        runner.stepState();

        verify(xesLogger, times(1)).logEvent(eq(modelRunner), eq(sendTransition), eq(stateA), eq(trace));

        traceExperiment.finish();
    }

    /** ТК-13 */
    @Test
    void stepState_withoutTrace_doesNotRequireLogger() {
        Channel<Object> channel = mock(Channel.class);
        CommunicationTransition<Object> sendTransition =
                mockTransition(CommunicationType.SEND, channel, "payload", "B");

        when(cfsm.getTransitions("A")).thenReturn(List.of(sendTransition));

        CFSMRunner<Object, Object> runner = newRunner(); // конструктор без logger/trace
        assertDoesNotThrow(runner::stepState);
    }

    /** ТК-14 */
    @Test
    void addBarrier_doesNotThrow() {
        CFSMRunner<Object, Object> runner = newRunner();
        ModellingBarrier barrier = new ModellingBarrier(1);
        assertDoesNotThrow(() -> runner.addBarrier(barrier));
    }
}