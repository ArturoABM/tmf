package mx.att.digital.api.tmf632.config;

import jakarta.annotation.PostConstruct;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;

/**
 * RestTemplate SSL Config para TMF632 (Party Management).
 */
@Configuration
public class RestTemplateConfig632 {

    @Value("${tmf632.ssl.trust-store}")
    private Resource trustStore;

    @Value("${tmf632.ssl.trust-store-password}")
    private String trustStorePassword;

    @PostConstruct
    public void debugSSLConfiguration() {
        System.out.println("=== AWS DEBUG - SSL CONFIGURATION ===");
        System.out.println("AWS_DEBUG - SSL TrustStore: " + trustStore);
        System.out.println("AWS_DEBUG - SSL TrustStore exists: " + (trustStore != null && trustStore.exists()));
        System.out.println("AWS_DEBUG - Java Home: " + System.getProperty("java.home"));
        System.out.println("AWS_DEBUG - SSL Properties:");
        System.out.println("  - javax.net.ssl.trustStore: " + System.getProperty("javax.net.ssl.trustStore"));
        System.out.println("  - javax.net.ssl.trustStorePassword: " + (System.getProperty("javax.net.ssl.trustStorePassword") != null ? "SET" : "NOT SET"));
        System.out.println("======================================");
    }

    @Bean(name = "restTemplate632")
    public RestTemplate restTemplate632() {
        try {

            SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(
                    trustStore.getURL(),
                    trustStorePassword.toCharArray()
                )
                .build();

            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext);

            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder
                .<ConnectionSocketFactory>create()
                .register("https", sslSocketFactory)
                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                .build();

            PoolingHttpClientConnectionManager connectionManager =
                new PoolingHttpClientConnectionManager(socketFactoryRegistry);
            connectionManager.setMaxTotal(50);
            connectionManager.setDefaultMaxPerRoute(10);

            HttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .build();

            HttpComponentsClientHttpRequestFactory requestFactory =
                new HttpComponentsClientHttpRequestFactory(httpClient);

            requestFactory.setConnectTimeout(5000);
            requestFactory.setConnectionRequestTimeout(5000);

            return new RestTemplate(requestFactory);

        } catch (Exception ex) {
            throw new RuntimeException("Error configurando SSL para TMF632", ex);
        }
    }
}