package ch.dulce.springjmsbridge.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("bridges.jmsfactories.artemis")
@Getter
@Setter
@ToString
public class ArtemisConFacConfig {

    private String brokerUrl;
    private String username;
    private String password;
}
