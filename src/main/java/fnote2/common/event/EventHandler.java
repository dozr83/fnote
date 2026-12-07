package fnote2.common.event;

/**
 * Created by dozr83 on 2019/6/7.
 */
public interface EventHandler<T> {
    void doHandle(AlterEvent<T> alterEvent);
}
