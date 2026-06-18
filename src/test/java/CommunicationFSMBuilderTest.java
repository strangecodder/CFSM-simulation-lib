
import fsm.api.CommunicationTransition;
import fsm.builder.CommunicationFSMBuilder;
import fsm.builder.StateBuilder;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.exceptions.InitialStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommunicationFSMBuilderTest {

    private CommunicationFSMBuilder<String, String> builder;

    @BeforeEach
    void setUp() {
        builder = CommunicationFSMBuilder.builder();
    }

    /** ТК-15 */
    @Test
    void testBuilderCreation() {
        assertNotNull(builder);
    }

    /** ТК-16 */
    @Test
    void initialContext_validContext_returnsSameBuilder() {
        String context = "TestContext";
        CommunicationFSMBuilder<String, String> result = builder.initialContext(context);
        assertSame(builder, result, "Should return same builder instance");
    }

    /** ТК-17 */
    @Test
    void initialState_validName_returnsStateBuilder() {
        StateBuilder<String, String, ?, ?> stateBuilder = builder.initialState("INIT");
        assertNotNull(stateBuilder);
    }

    /** ТК-18 */
    @Test
    void state_validName_returnsStateBuilder() {
        StateBuilder<String, String, ?, ?> stateBuilder = builder.state("STATE_A");
        assertNotNull(stateBuilder);
    }

    /** ТК-19 */
    @Test
    void build_initialStateConfigured_returnsFSM() {
        CommunicationFSMBuilder<String, String> builder = CommunicationFSMBuilder.builder();

        builder.initialState("INIT")
                .entryAction(ctx -> {})
                .buildState();

        CommunicationFiniteStateMachineImpl<String, String> fsm = builder.build();

        assertNotNull(fsm);
    }

    /** ТК-20 */
    @Test
    void build_initialStateNotConfigured_throwsInitialStateException() {
        CommunicationFSMBuilder<String, String> emptyBuilder = CommunicationFSMBuilder.builder();

        InitialStateException exception = assertThrows(InitialStateException.class, emptyBuilder::build);
        assertTrue(exception.getMessage().contains("Initial state name is null"));
    }

    /** ТК-21 */
    @Test
    void addTransition_validTransition_doesNotThrow() {
        CommunicationTransition<String> mockTransition = mock(CommunicationTransition.class);
        assertDoesNotThrow(() -> builder.addTransition(mockTransition));
    }
}
