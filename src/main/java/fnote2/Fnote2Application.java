package fnote2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;

/**
 * @author dozr83
 */
@SpringBootApplication
@ImportResource(locations = "classpath:spring/spring-config-all.xml")
public class Fnote2Application {

    public static void main(String[] args) {
        // 数据目录默认相对路径 ..（IDE 启动时使用）；BackTool 启动前会覆盖该属性
        if (System.getProperty("flyRoot") == null) {
            System.setProperty("flyRoot", "..");
        }
        SpringApplication.run(Fnote2Application.class, args);
    }

}
