package fsm.logger;

import fsm.api.State;
import fsm.api.Transition;
import fsm.api.playback.modelling.ModelRunner;
import org.deckfour.xes.model.XEvent;
import org.deckfour.xes.model.XTrace;
import org.deckfour.xes.model.impl.XAttributeLiteralImpl;
import org.deckfour.xes.out.XesXmlSerializer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class XesLogger {

    public void logEvent(ModelRunner modelRunner, Transition<?> transition, State<?,?> currentState, XTrace trace) {
        XEvent event = modelRunner.factory.createEvent();
        event.getAttributes().put("concept:name", new XAttributeLiteralImpl("concept:name", transition.getEvent().toString()));
        event.getAttributes().put("concept:position", new XAttributeLiteralImpl("concept:position", currentState.getStateName()));

        long startEvent = modelRunner.getStartDateTime().getTime() + (long) modelRunner.getModel().presentTime().getTimeAsDouble()*1000;

        event.getAttributes().put("timestamp:start", modelRunner.factory.createAttributeTimestamp("timestamp:start", startEvent, null));
        if( transition.getDelay()!=null ){
            long d = transition.getDelay().getDelayValue();
            long endTime = startEvent + TimeUnit.MILLISECONDS.convert(transition.getDelay().getDelayValue(),transition.getDelay().getTimeUnit());
            event.getAttributes().put("timestamp:end", modelRunner.factory.createAttributeTimestamp("timestamp:end", endTime, null));
        }
        trace.add(event);
    }

    public void createXesFile(ModelRunner modelRunner, String path) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(path)) {
            XesXmlSerializer serializer = new XesXmlSerializer();

            serializer.serialize(modelRunner.log, fileOutputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
