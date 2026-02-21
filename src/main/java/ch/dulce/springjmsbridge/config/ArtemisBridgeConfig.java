package ch.dulce.springjmsbridge.config;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("bridges.artemis")
@Getter
@Setter
@ToString
public class ArtemisBridgeConfig {

    private List<Bridges> bridges;

    @Setter
    @Getter
    public static class Bridges {
        private String source;
        private String target;
    }
}
