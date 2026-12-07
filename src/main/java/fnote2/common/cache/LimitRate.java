package fnote2.common.cache;

/**
 * @author dozr83
 */
public interface LimitRate {
    //限流
    boolean isHotLimit(String id);
}
