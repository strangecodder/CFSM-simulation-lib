
import fsm.api.Channel;
import fsm.builder.CommunicationFSMBuilder;
import fsm.builder.CommunicationTransitionBuilder;
import fsm.builder.StateBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunicationTransitionBuilderTest {

    private CommunicationFSMBuilder<String, String> rootMock;
    private StateBuilder<String, String, CommunicationFSMBuilder<String, String>, CommunicationTransitionBuilder<String, String, CommunicationFSMBuilder<String, String>>> parentMock;

    private CommunicationTransitionBuilder<String, String, CommunicationFSMBuilder<String, String>> transitionBuilder;

    @BeforeEach
    void setUp() {
        rootMock = mock(CommunicationFSMBuilder.class);
        parentMock = mock(StateBuilder.class);

        transitionBuilder = new CommunicationTransitionBuilder<>("SOURCE", rootMock);
    }

    /** ТК-22 */
    @Test
    void onEvent_validEvent_returnsSameBuilder() {
        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.onEvent("EVENT_A");
        assertSame(transitionBuilder, result);
    }

    /** ТК-23 */
    @Test
    void withDelay_validLong_returnsSameBuilder() {
        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.withDelay(100L);
        assertSame(transitionBuilder, result);
    }

    /** ТК-24 */
    @Test
    void withDelay_validDelayAndTimeUnit_returnsSameBuilder() {
        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.withDelay(100L, TimeUnit.MILLISECONDS);
        assertSame(transitionBuilder, result);
    }

    /** ТК-25 */
    @Test
    void to_validDestination_returnsSameBuilder() {
        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.to("DEST");
        assertSame(transitionBuilder, result);
    }

    /** ТК-26 */
    @Test
    void sendTo_validChannelAndPayload_returnsSameBuilder() {
        Channel<Object> channel = mock(Channel.class);
        Object payload = "DATA";

        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.sendTo(channel, payload);

        assertSame(transitionBuilder, result);
    }

    /** ТК-27 */
    @Test
    void listenOn_validChannelAndPayload_returnsSameBuilder() {
        Channel<Object> channel = mock(Channel.class);
        Object payload = "DATA";

        CommunicationTransitionBuilder<String, String, ?> result = transitionBuilder.listenOn(channel, payload);

        assertSame(transitionBuilder, result);
    }

    /** ТК-28 */
    @Test
    void endConfigure_transitionConfigured_returnsParentAndAddsTransition() {
        transitionBuilder.to("DEST").onEvent("E1");

        try {
            java.lang.reflect.Field parentField = CommunicationTransitionBuilder.class.getSuperclass().getDeclaredField("parentStateBuilder");
            parentField.setAccessible(true);
            parentField.set(transitionBuilder, parentMock);
        } catch (Exception e) {
        }

        StateBuilder<?, ?, ?, ?> result = transitionBuilder.endConfigure();

        assertNotNull(result);
        verify(rootMock).addTransition(any());
    }
}