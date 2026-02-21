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
                String name = registerBridge(registry, ArtemisToMqBridge.class, artemisFactoryFactory, mqConFactoryFactory,
                        artemisBridgeConfig.getSource(), artemisBridgeConfig.getTarget());
                context.getBean(name, ArtemisToMqBridge.class);
            }

            for (MQBridgeConfig.Bridges mqBridgeConfig : mqBridgeConfigs.getBridges()) {
                String name = registerBridge(registry, MqToArtemisBridge.class, mqConFactoryFactory, artemisFactoryFactory,
                        mqBridgeConfig.getSource(), mqBridgeConfig.getTarget());
                context.getBean(name, MqToArtemisBridge.class);
            }
        };
    }

    private String registerBridge(BeanDefinitionRegistry registry, Class bridgeClass, Object sourceFactory, Object targetFactory,
                                  String sourceQueue, String targetQueue) {
        String desc = sourceQueue + " -> " + targetQueue;
        BeanDefinitionBuilder b = BeanDefinitionBuilder
                .genericBeanDefinition(bridgeClass)
                .setInitMethodName("start")
                .setDestroyMethodName("stop")
                .addConstructorArgValue(sourceFactory)
                .addConstructorArgValue(targetFactory)
                .addConstructorArgValue(sourceQueue)
                .addConstructorArgValue(targetQueue)
                .addConstructorArgValue(desc)
                .setScope(BeanDefinition.SCOPE_SINGLETON);
        registry.registerBeanDefinition(desc, b.getBeanDefinition());
        return desc;
    }
}
