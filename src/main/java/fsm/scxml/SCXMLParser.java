package fsm.scxml;

import fsm.api.CommunicationTransition;
import fsm.api.State;
import fsm.core.*;
import org.w3c.dom.*;

import javax.xml.parsers.*;
import java.io.File;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class SCXMLParser {

    private static final String CHAN_NS_URI = "urn:fsm:channel:1.0";

    public List<CommunicationFiniteStateMachineImpl> parse(String filePath) throws Exception {
        File xmlFile = new File(filePath);

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(xmlFile);
        doc.getDocumentElement().normalize();

        List<CommunicationFiniteStateMachineImpl> machines = new ArrayList<>();

        Map<String, ChannelImpl<Object>> globalChannels = parseChannels(doc);
        NodeList scxmlNodes = doc.getElementsByTagName("scxml");

        for (int i = 0; i < scxmlNodes.getLength(); i++) {
            Element scxmlElement = (Element) scxmlNodes.item(i);

            CommunicationFiniteStateMachineImpl<?,?> machine = parseStateMachine(scxmlElement, globalChannels);
            machines.add(machine);
        }

        return machines;
    }

    private CommunicationFiniteStateMachineImpl parseStateMachine(Element scxmlElement, Map<String, ChannelImpl<Object>> globalChannels) {
        String initialId = scxmlElement.getAttribute("initial");
        String machineId = scxmlElement.getAttribute("id");

        Map<String, State<String, Object>> stateMap = new HashMap<>();
        List<CommunicationTransition<String>> transitions = new ArrayList<>();
        Map<CommunicationTransition<String>, ChannelImpl<Object>> transitionsChannelsMap = new HashMap<>();

        NodeList stateNodes = scxmlElement.getElementsByTagName("state");

        for (int i = 0; i < stateNodes.getLength(); i++) {
            Element stateElement = (Element) stateNodes.item(i);
            String stateId = stateElement.getAttribute("id");

            State<String, Object> stateObj = new StateImpl<>(stateId,null,false);
            stateMap.put(stateId, stateObj);

            NodeList transitionNodes = stateElement.getElementsByTagName("transition");
            for (int j = 0; j < transitionNodes.getLength(); j++) {
                Element transElement = (Element) transitionNodes.item(j);

                String event = transElement.getAttribute("event");
                String target = transElement.getAttribute("target");

                String sendChannelId = getAttributeNS(transElement, "send");
                String listenChannelId = getAttributeNS(transElement, "listen");
                String valueStr = getAttributeNS(transElement, "value");
                String expectedStr = getAttributeNS(transElement, "expected");
                String delayStr = getAttributeNS(transElement, "delay");

                CommunicationType communicationType;

                Object value = null;
                if(!sendChannelId.isEmpty()){
                    communicationType = CommunicationType.SEND;
                    value = valueStr;
                }else if(!listenChannelId.isEmpty()){
                    communicationType = CommunicationType.RECEIVE;
                    value = expectedStr;
                }else {
                    communicationType =  CommunicationType.TRANSITION;
                }

                CommunicationTransition<String> transition = new CommunicationTransitionImpl<String>(
                        stateId,
                        target,
                        event,
                        parseDelay(delayStr),
                        communicationType,
                        globalChannels.get( (!sendChannelId.isEmpty()) ? sendChannelId : (!listenChannelId.isEmpty()) ? listenChannelId : null ),
                        value
                );

                transitions.add(transition);

                if (sendChannelId != null && !sendChannelId.isEmpty()) {
                    ChannelImpl<Object> ch = globalChannels.get(sendChannelId);
                    if (ch != null) transitionsChannelsMap.put(transition, ch);
                } else if (listenChannelId != null && !listenChannelId.isEmpty()) {
                    ChannelImpl<Object> ch = globalChannels.get(listenChannelId);
                    if (ch != null) transitionsChannelsMap.put(transition, ch);
                }
            }
        }

        State<String, Object> initialState = stateMap.get(initialId);

        // todo: потом подумать над контекстом
        return new CommunicationFiniteStateMachineImpl(
                machineId,
                initialState,
                stateMap,
                transitions,
                null,
                transitionsChannelsMap
        );
    }

    private Map<String, ChannelImpl<Object>> parseChannels(Document doc) {
        Map<String, ChannelImpl<Object>> channels = new HashMap<>();
        NodeList channelNodes = doc.getElementsByTagNameNS(CHAN_NS_URI, "channel");

        for (int i = 0; i < channelNodes.getLength(); i++) {
            Element chElem = (Element) channelNodes.item(i);
            String id = chElem.getAttribute("id");

            ChannelImpl<Object> channel = new ChannelImpl<>(id);
            channels.put(id, channel);
        }
        return channels;
    }

    private String getAttributeNS(Element element, String localName) {
        return element.getAttributeNS(CHAN_NS_URI, localName);
    }

    public static Delay parseDelay(String durationString) {
        if (durationString == null || durationString.isEmpty()) {
            return null;
        }

        Duration duration = Duration.parse(durationString);
        long seconds = duration.getSeconds();
        int nanos = duration.getNano();

        if (nanos == 0 && seconds % 3600 == 0) {
            return new Delay(seconds / 3600, TimeUnit.HOURS);
        }

        if (nanos == 0 && seconds % 60 == 0) {
            return new Delay(seconds / 60, TimeUnit.MINUTES);
        }

        if (nanos == 0) {
            return new Delay(seconds, TimeUnit.SECONDS);
        }

        long totalNanos = duration.toNanos();
        if (totalNanos % 1_000_000 == 0) {
            return new Delay(totalNanos / 1_000_000, TimeUnit.MILLISECONDS);
        }

        if (totalNanos % 1_000 == 0) {
            return new Delay(totalNanos / 1_000, TimeUnit.MICROSECONDS);
        }

        return new Delay(totalNanos, TimeUnit.NANOSECONDS);
    }

}