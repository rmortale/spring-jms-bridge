package ch.dulce.springjmsbridge.factory;

import lombok.RequiredArgsConstructor;
import org.apache.activemq.artemis.jms.bridge.ConnectionFactoryFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

import javax.jms.ConnectionFactory;

@RequiredArgsConstructor
public class ArtemisFactoryFactory implements ConnectionFactoryFactory {

    private final String brokerUrl;
    private final String username;
    private final String password;

    @Override
    public ConnectionFactory createConnectionFactory() {
        return new ActiveMQConnectionFactory(brokerUrl, username, password);
    }
}
