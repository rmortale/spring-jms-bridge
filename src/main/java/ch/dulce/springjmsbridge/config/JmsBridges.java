package ch.dulce.springjmsbridge.config;

import ch.dulce.springjmsbridge.bridge.ArtemisToMqBridge;
import ch.dulce.springjmsbridge.bridge.MqToArtemisBridge;
import ch.dulce.springjmsbridge.factory.ArtemisFactoryFactory;
import ch.dulce.springjmsbridge.factory.MQFactoryFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class JmsBridges {

    @Bean
    public ArtemisFactoryFactory artemisFactoryFactory(ArtemisConFacConfig artemisConFacConfig) {
        return new ArtemisFactoryFactory(artemisConFacConfig.getBrokerUrl(),
                artemisConFacConfig.getUsername(), artemisConFacConfig.getPassword());
    }

    @Bean
    public MQFactoryFactory mqConFactoryFactory(MQConFacConfig mqConFacConfig, SslBundles sslBundles) {
        return new MQFactoryFactory(mqConFacConfig.getUsername(), mqConFacConfig.getPassword(),
                mqConFacConfig.getHost(), mqConFacConfig.getPort(), mqConFacConfig.getChannel(),
                mqConFacConfig.getQueueManager(), mqConFacConfig.getSslCipherSuite(), mqConFacConfig.getSslBundleName(),
                sslBundles);
    }

    @Bean
    public CommandLineRunner runner(ConfigurableApplicationContext context,
                                    ArtemisFactoryFactory artemisFactoryFactory,
                                    MQFactoryFactory mqConFactoryFactory,
                                    ArtemisBridgeConfig artemisBridgeConfigs,
                                    MQBridgeConfig mqBridgeConfigs) {
        return args -> {
            BeanDefinitionRegistry registry = (BeanDefinitionRegistry) context.getBeanFactory();
            for (ArtemisBridgeConfig.Bridges artemisBridgeConfig : artemisBridgeConfigs.getBridges()) {
                BeanDefinitionBuilder builder = BeanDefinitionBuilder
                        .genericBeanDefinition(ArtemisToMqBridge.class)
                        .setInitMethodName("start")
                        .setDestroyMethodName("stop")
                        .addConstructorArgValue(artemisFactoryFactory)
                        .addConstructorArgValue(mqConFactoryFactory)
                        .addConstructorArgValue(artemisBridgeConfig.getSource())
                        .addConstructorArgValue(artemisBridgeConfig.getTarget())
                        .addConstructorArgValue(artemisBridgeConfig.getSource() + " -> " + artemisBridgeConfig.getTarget())
                        .setScope(BeanDefinition.SCOPE_SINGLETON);

                registry.registerBeanDefinition(artemisBridgeConfig.getSource() + " -> " + artemisBridgeConfig.getTarget(), builder.getBeanDefinition());
                var bridge = context.getBean(artemisBridgeConfig.getSource() + " -> " + artemisBridgeConfig.getTarget(), ArtemisToMqBridge.class);
            }

            for (MQBridgeConfig.Bridges mqBridgeConfig : mqBridgeConfigs.getBridges()) {
                BeanDefinitionBuilder builder = BeanDefinitionBuilder
                        .genericBeanDefinition(MqToArtemisBridge.class)
                        .setInitMethodName("start")
                        .setDestroyMethodName("stop")
                        .addConstructorArgValue(mqConFactoryFactory)
                        .addConstructorArgValue(artemisFactoryFactory)
                        .addConstructorArgValue(mqBridgeConfig.getSource())
                        .addConstructorArgValue(mqBridgeConfig.getTarget())
                        .addConstructorArgValue(mqBridgeConfig.getSource() + " -> " + mqBridgeConfig.getTarget())
                        .setScope(BeanDefinition.SCOPE_SINGLETON);

                registry.registerBeanDefinition(mqBridgeConfig.getSource() + " -> " + mqBridgeConfig.getTarget(), builder.getBeanDefinition());
                var bridge = context.getBean(mqBridgeConfig.getSource() + " -> " + mqBridgeConfig.getTarget(), MqToArtemisBridge.class);

            }
        };
    }

}
