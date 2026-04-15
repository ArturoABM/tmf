package mx.att.digital.api.tmf632.infrastructure.out.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

class RestTemplateConfig632Test {

    @Test
     void testRestTemplate632Success() throws Exception {
        RestTemplateConfig632 config = new RestTemplateConfig632();
        RestTemplate restTemplate = config.restTemplate632();

        assertNotNull(restTemplate);
        assertTrue(restTemplate.getRequestFactory() 
                   instanceof HttpComponentsClientHttpRequestFactory);

        HttpComponentsClientHttpRequestFactory factory =
            (HttpComponentsClientHttpRequestFactory) restTemplate.getRequestFactory();

        // Reflexión sobre el campo 'connectTimeout'
        Field ctField = factory.getClass().getDeclaredField("connectTimeout");
        ctField.setAccessible(true);
        long connectTimeout = ctField.getLong(factory);
        assertEquals(5000, connectTimeout, "ConnectTimeout debe ser 5000ms");

        // Reflexión sobre el campo 'connectionRequestTimeout'
        Field crtField = factory.getClass().getDeclaredField("connectionRequestTimeout");
        crtField.setAccessible(true);
        long connectionRequestTimeout = crtField.getLong(factory);
        assertEquals(5000, connectionRequestTimeout, 
                     "ConnectionRequestTimeout debe ser 5000ms");
    }

    @Test
    void testRestTemplate632ExceptionPath() {
        try (MockedStatic<HttpClients> mocked = mockStatic(HttpClients.class)) {
            mocked.when(HttpClients::custom)
                  .thenThrow(new RuntimeException("simulated failure"));

            RestTemplateConfig632 config = new RestTemplateConfig632();
            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    config::restTemplate632,
                    "Debe lanzar IllegalStateException en caso de fallo interno"
            );
            assertTrue(ex.getMessage().contains("Error configurando SSL para TMF632"));
            assertEquals("simulated failure", ex.getCause().getMessage());
        }
    }
}
