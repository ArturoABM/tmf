package mx.att.digital.api.tmf632.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Agrega el PrepaidAuthInterceptor a todos los RestTemplate ya construidos.
 * Esto permite que CustomerPrepaidConnectorClient siga usando getForEntity(...)
 * y AUN ASI envíe Authorization para el endpoint PREPAID real.
 * <p>
 * No afecta los tests porque ellos suelen mockear RestTemplate y/o usar baseUrl fake;
 * además el interceptor solo actúa cuando la URL contiene 'customer-prepaid-connector'.
 */
@Component
public class PrepaidAuthInterceptorRegistrar implements BeanPostProcessor {

    @Value("${tmf632.customer-prepaid.username:admin}")
    private String username;

    @Value("${tmf632.customer-prepaid.password:admin123}")
    private String password;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RestTemplate rt) {
            List<ClientHttpRequestInterceptor> list = new ArrayList<>(rt.getInterceptors());
            // Evitar duplicados
            boolean exists = list.stream().anyMatch(i -> i instanceof PrepaidAuthInterceptor);
            if (!exists) {
                list.add(new PrepaidAuthInterceptor(username, password));
                rt.setInterceptors(list);
            }
        }
        return bean;
    }
}