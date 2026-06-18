import fsm.builder.CommunicationFSMBuilder;
import fsm.builder.CommunicationTransitionBuilder;
import fsm.builder.StateBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StateBuilderTest {

    private CommunicationFSMBuilder<String, String> rootMock;
    private CommunicationTransitionBuilder<String, String, CommunicationFSMBuilder<String, String>> childMock;
    private StateBuilder<String, String, CommunicationFSMBuilder<String, String>, CommunicationTransitionBuilder<String, String, CommunicationFSMBuilder<String, String>>> stateBuilder;

    @BeforeEach
    void setUp() {
        rootMock = mock(CommunicationFSMBuilder.class);
        childMock = mock(CommunicationTransitionBuilder.class);

        stateBuilder = new StateBuilder<>("STATE_A", rootMock, childMock);
    }

    /** ТК-29 */
    @Test
    void testEntryAction() {
        Consumer<fsm.core.Context<String, String>> action = ctx -> {};
        StateBuilder<?, ?, ?, ?> result = stateBuilder.entryAction(action);

        assertSame(stateBuilder, result);
    }

    /** ТК-30 */
    @Test
    void testEntryActionThrowsIfNull() {
        assertThrows(RuntimeException.class, () -> stateBuilder.entryAction(null));
    }

    /** ТК-31 */
    @Test
    void testEndState() {
        StateBuilder<?, ?, ?, ?> result = stateBuilder.endState();
        assertSame(stateBuilder, result);
    }

    /** ТК-32 */
    @Test
    void testAddTransition() {
        var result = stateBuilder.addTransition();
        assertSame(childMock, result);
    }
}