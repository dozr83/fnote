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
        SpringApplication.run(Fnote2Application.class, args);
    }

}
