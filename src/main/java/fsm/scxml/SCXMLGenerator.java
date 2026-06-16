package fsm.scxml;

import fsm.api.Channel;
import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.core.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class SCXMLGenerator {

    private static final String CHAN_NS_URI = "urn:fsm:channel:1.0";
    private static final String SCXML_NS_URI = "http://www.w3.org/2005/07/scxml";

    public void createSCXML(String path, List<CommunicationFiniteStateMachineImpl> machines, List<Channel<?>> channels) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(path + ".scxml")) {
            fileOutputStream.write(generate(machines, channels).getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String generate(List<CommunicationFiniteStateMachineImpl> machines, List<Channel<?>> channels) {
        StringBuilder xml = new StringBuilder();

        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<system xmlns:chan=\"").append(CHAN_NS_URI).append("\">\n");

        xml.append("  <chan:channels>\n");
        if (channels != null) {
            for (Channel<?> channel : channels) {
                xml.append("    <chan:channel id=\"").append(escapeXml(channel.getName())).append("\"/>\n");
            }
        }
        xml.append("  </chan:channels>\n");

        if (machines != null) {
            for (CommunicationFiniteStateMachineImpl machine : machines) {
                xml.append(generateMachine(machine)).append("\n");
            }
        }

        xml.append("</system>");
        return xml.toString();
    }

    private String generateMachine(CommunicationFiniteStateMachineImpl machine) {
        StringBuilder sb = new StringBuilder();

        String initialId = machine.getInitialState().getStateName();

        sb.append("  <scxml xmlns=\"").append(SCXML_NS_URI).append("\"")
                .append(" initial=\"").append(escapeXml(initialId)).append("\"")
                .append(" version=\"1.0\">\n");

        for (Object obj : machine.getStateMap().values()) {
            State<?, ?> state = (State<?, ?>) obj;
            List<?> transitions = machine.getTransitions(state.getStateName());
            sb.append(generateState(state, transitions));
        }

        sb.append("  </scxml>");
        return sb.toString();
    }

    private String generateState(State<?, ?> state, List<?> transitionsList) {
        StringBuilder sb = new StringBuilder();
        String stateId = state.getStateName();

        sb.append("    <state id=\"").append(escapeXml(stateId)).append("\">\n");

        if (transitionsList != null) {
            for (Object transObj : transitionsList) {
                CommunicationTransition<?> transition = (CommunicationTransition<?>) transObj;

                if (stateId.equals(transition.getSourceStateName())) {
                    sb.append(generateTransition(transition));
                }
            }
        }

        sb.append("    </state>\n");
        return sb.toString();
    }

    private String generateTransition(CommunicationTransition<?> transition) {
        StringBuilder sb = new StringBuilder();

        String eventStr = (transition.getEvent() != null) ? transition.getEvent().toString() : "";
        String targetStr = (transition.getDestinationState() != null) ? transition.getDestinationState().toString() : "";

        sb.append("      <transition")
                .append(" event=\"").append(escapeXml(eventStr)).append("\"")
                .append(" target=\"").append(escapeXml(targetStr)).append("\"");

        if (transition.getDelay() != null) {
            sb.append(" chan:delay=\"").append(formatDelay(transition.getDelay())).append("\"");
        }

        CommunicationType type = transition.getCommunicationType();

        if (type == CommunicationType.SEND) {
            sb.append(" chan:send=\"").append(escapeXml(transition.getChannel().getName())).append("\"");
            Object value = transition.getCommunicationValue();
            sb.append(" chan:value=\"").append(escapeXml(String.valueOf(value))).append("\"");
        } else if (type == CommunicationType.RECEIVE) {
            sb.append(" chan:listen=\"").append(escapeXml(transition.getChannel().getName())).append("\"");
            Object value = transition.getCommunicationValue();
            sb.append(" chan:expected=\"").append(escapeXml(String.valueOf(value))).append("\"");
        }

        sb.append("/>\n");
        return sb.toString();
    }

    private String formatDelay(Delay delay) {
        Duration duration = Duration.of(delay.getDelayValue(), delay.getTimeUnit().toChronoUnit());
        return duration.toString();
    }

    private String escapeXml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}