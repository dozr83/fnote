package fnote2.plugin;

/**
 * 插件能力门面：插件构造函数只允许接收本对象，禁止直接依赖 SpringContextHolder。
 * 白名单规则：插件需要内核能力时，在 context 上增加方法（由内核注入实现），插件不得自行取 Spring 容器。
 * @author dozr83
 */
public class PluginContext {

    /**
     * 插件日志输出（占位，后续可接 slf4j / 内核日志通道）
     */
    public void log(String msg) {
        System.out.println("[plugin] " + msg);
    }
}
