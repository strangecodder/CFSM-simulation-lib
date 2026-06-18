package fsm.logger;

import fsm.api.State;
import fsm.api.Transition;
import fsm.api.playback.modelling.ModelRunner;
import org.deckfour.xes.factory.XFactory;
import org.deckfour.xes.factory.XFactoryRegistry;
import org.deckfour.xes.model.XEvent;
import org.deckfour.xes.model.XLog;
import org.deckfour.xes.model.XTrace;
import org.deckfour.xes.model.impl.XAttributeLiteralImpl;
import org.deckfour.xes.out.XesXmlSerializer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class XesLogger {

    private XFactory factory;
    private XLog log;

    public XesLogger() {

    }

    public XesLogger(String modelName) {
        factory = XFactoryRegistry.instance().currentDefault();
        log = factory.createLog();
        log.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", modelName));
    }

    public XTrace createTrace(String traceName){
        XTrace trace = factory.createTrace();
        log.add(trace);
        trace.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", traceName));
        return trace;
    }

    public void logEvent(ModelRunner modelRunner, Transition<?> transition, State<?,?> currentState, XTrace trace) {
        XEvent event = factory.createEvent();
        event.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", transition.getEvent().toString()));
        event.getAttributes().put("concept:position", new XAttributeLiteralImpl("concept:position", currentState.getStateName()));

        long startEvent = modelRunner.getStartDateTime().getTime() + (long) modelRunner.getModel().presentTime().getTimeAsDouble()*1000;

        event.getAttributes().put("timestamp:start", factory.createAttributeTimestamp("timestamp:start", startEvent, null));
        if( transition.getDelay()!=null ){
            long endTime = startEvent + TimeUnit.MILLISECONDS.convert(transition.getDelay().getDelayValue(),transition.getDelay().getTimeUnit());
            event.getAttributes().put("timestamp:end", factory.createAttributeTimestamp("timestamp:end", endTime, null));
        }
        trace.add(event);
    }

    public XLog createXesFile(ModelRunner modelRunner, String path) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(path)) {
            XesXmlSerializer serializer = new XesXmlSerializer();

            serializer.serialize(modelRunner.getLogger().log, fileOutputStream);
            return modelRunner.getLogger().log;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void createXesFile(String path) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(path)) {
            XesXmlSerializer serializer = new XesXmlSerializer();
            serializer.serialize(log, fileOutputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void printLogStat(ModelRunner modelRunner){
        System.out.println("\n СТАТИСТИКА ПО ЛОГУ ");
        XLog localLog = modelRunner.getLogger().log;
        Map<String, Map<String, Integer>> stats = new HashMap<>();

        for (XTrace trace : localLog) {
            String fsmName = "defaultName";
            if (trace.getAttributes().containsKey("concept:name")) {
                fsmName = trace.getAttributes().get("concept:name").toString();
            }

            if (!stats.containsKey(fsmName)) {
                stats.put(fsmName, new HashMap<>());
            }

            for (XEvent event : trace) {
                String stateName = "Unknown";
                if (event.getAttributes().containsKey("concept:name")) {
                    stateName = event.getAttributes().get("concept:name").toString();
                }

                Map<String, Integer> fsmStats = stats.get(fsmName);
                fsmStats.put(stateName, fsmStats.getOrDefault(stateName, 0) + 1);
            }
        }

        for (Map.Entry<String, Map<String, Integer>> entry : stats.entrySet()) {
            System.out.println("Автомат: " + entry.getKey());
            for (Map.Entry<String, Integer> stateEntry : entry.getValue().entrySet()) {
                System.out.printf("  - Состояние %-20s: %d раз(а)%n", stateEntry.getKey(), stateEntry.getValue());
            }
            System.out.println("  Всего событий: " + entry.getValue().values().stream().mapToInt(Integer::intValue).sum());
            System.out.println();
        }
    }
}
