package fnote2.common.event;

/**
 * @author dozr83
 */
public class AlterEvent<T> {
    private T eventObj;

    public AlterEvent(T eventObj) {
        this.eventObj = eventObj;
    }

    public T getEventObj() {
        return eventObj;
    }

    public void setEventObj(T eventObj) {
        this.eventObj = eventObj;
    }
}
