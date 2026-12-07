package fnote2.common.util;

/**
 * 用于处理已经有返回值,需要截断执行程序场景
 * @author dozr83
 */
public class BreakException extends Exception{
    public BreakException() {
    }

    public BreakException(String message) {
        super(message);
    }
}
