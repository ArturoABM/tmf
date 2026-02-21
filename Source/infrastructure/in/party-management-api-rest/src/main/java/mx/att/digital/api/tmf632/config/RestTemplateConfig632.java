package mx.att.digital.api.tmf632.config;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;
import java.time.Duration;

/**
 * RestTemplate SSL Config para TMF632 (Party Management).
 */
@Configuration
public class RestTemplateConfig632 {

    @Value("${tmf632.ssl.trust-store}")
    private Resource trustStore;

    @Value("${tmf632.ssl.trust-store-password}")
    private String trustStorePassword;

    /**
     * Configures and creates a RestTemplate with custom SSL settings for TMF632.
     * Loads trust material from the configured trust store and sets up
     * connection pooling with custom timeout values.
     *
     * @return configured RestTemplate instance
     * @throws IllegalStateException if SSL configuration fails
     */
    @Bean(name = "restTemplate632")
    @SuppressWarnings({"java:S1874", "deprecation"})
    public RestTemplate restTemplate632() {
        try {

            SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(
                    trustStore.getURL(),
                    trustStorePassword.toCharArray()
                )
                .build();

            SSLConnectionSocketFactory sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
                .setSslContext(sslContext)
                .build();

            PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setSSLSocketFactory(sslSocketFactory)
                .setMaxConnTotal(50)
                .setMaxConnPerRoute(10)
                .build();

            HttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(
                    org.apache.hc.client5.http.config.RequestConfig.custom()
                        .setConnectionRequestTimeout(org.apache.hc.core5.util.Timeout.ofMilliseconds(5000))
                        .build()
                )
                .build();

            HttpComponentsClientHttpRequestFactory requestFactory =
                new HttpComponentsClientHttpRequestFactory(httpClient);

            requestFactory.setConnectTimeout(Duration.ofMillis(5000));

            return new RestTemplate(requestFactory);

        } catch (Exception ex) {
            throw new IllegalStateException("Error configurando SSL para TMF632", ex);
        }
    }
}
