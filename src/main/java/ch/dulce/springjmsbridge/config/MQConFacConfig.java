package ch.dulce.springjmsbridge.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("bridges.jmsfactories.mq")
@Getter
@Setter
@ToString
public class MQConFacConfig {
    private String username;
    private String password;
    private String host;
    private int port;
    private String channel;
    private String queueManager;
    private String sslCipherSuite;
    private String sslBundleName;
}
