package ch.dulce.springjmsbridge.factory;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.apache.activemq.artemis.jms.bridge.ConnectionFactoryFactory;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.util.StringUtils;

import javax.jms.ConnectionFactory;

@Getter
@Setter
@RequiredArgsConstructor
public class MQFactoryFactory implements ConnectionFactoryFactory {

    private final String username;
    private final String password;
    private final String host;
    private final int port;
    private final String channel;
    private final String queueManager;
    private final String sslCipherSuite;
    private final String sslBundleName;
    private final SslBundles sslBundles;

    @Override
    public ConnectionFactory createConnectionFactory() throws Exception {
        MQConnectionFactory cf = new MQConnectionFactory();
        cf.setHostName(host);
        cf.setPort(port);
        cf.setChannel(channel);
        cf.setQueueManager(queueManager);
        cf.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        cf.setStringProperty(WMQConstants.USERID, username);
        cf.setStringProperty(WMQConstants.PASSWORD, password);
        if (StringUtils.hasText(sslCipherSuite)) {
            cf.setSSLCipherSuite(sslCipherSuite);
        }
        if (StringUtils.hasText(sslBundleName)) {
            SslBundle bundle = sslBundles.getBundle(sslBundleName);
            cf.setSSLSocketFactory(bundle.createSslContext().getSocketFactory());
        }
        return cf;
    }


}
