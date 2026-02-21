package ch.dulce.springjmsbridge;

import ch.dulce.springjmsbridge.config.ArtemisBridgeConfig;
import ch.dulce.springjmsbridge.config.ArtemisConFacConfig;
import ch.dulce.springjmsbridge.config.MQBridgeConfig;
import ch.dulce.springjmsbridge.config.MQConFacConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jms.artemis.ArtemisAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

//@ImportResource({"file:config/factories.xml", "file:config/bridges.xml"})
@EnableConfigurationProperties({ArtemisConFacConfig.class, MQConFacConfig.class, ArtemisBridgeConfig.class, MQBridgeConfig.class})
@SpringBootApplication(exclude = {ArtemisAutoConfiguration.class})
public class SpringJmsBridgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringJmsBridgeApplication.class, args);
    }

}
