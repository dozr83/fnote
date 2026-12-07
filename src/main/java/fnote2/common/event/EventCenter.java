package fnote2.common.event;

import java.util.List;

/**
 * @author dozr83
 */
public class EventCenter {
    private List<EventHandler> eventHandlers;

    public void fire(AlterEvent alterEvent) {
        eventHandlers.forEach(handler -> handler.doHandle(alterEvent));
    }

    public void setEventHandlers(List<EventHandler> eventHandlers) {
        this.eventHandlers = eventHandlers;
    }

}
