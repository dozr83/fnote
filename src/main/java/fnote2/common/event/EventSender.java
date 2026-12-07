package fnote2.common.event;

/**
 * Created by dozr83 on 2020/2/8.
 */
public class EventSender {

    public static void sendEvent(AlterEvent alterEvent) {
        EvntDB.offer(alterEvent);
    }

}
