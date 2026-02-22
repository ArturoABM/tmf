package mx.att.digital.api.tmf632.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Prepaid auth interceptor registrar test.
 */
class PrepaidAuthInterceptorRegistrarTest {

    private PrepaidAuthInterceptorRegistrar registrar;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        registrar = new PrepaidAuthInterceptorRegistrar();
        ReflectionTestUtils.setField(registrar, "username", "testuser");
        ReflectionTestUtils.setField(registrar, "password", "testpass");
    }

    /**
     * Test post process after initialization with rest template adds interceptor.
     */
    @Test
    void testPostProcessAfterInitialization_WithRestTemplate_AddsInterceptor() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();
        String beanName = "restTemplate";

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        assertEquals(restTemplate, result);

        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        assertEquals(1, interceptors.size());
        assertTrue(interceptors.get(0) instanceof PrepaidAuthInterceptor);
    }

    /**
     * Test post process after initialization with rest template does not add duplicate.
     */
    @Test
    void testPostProcessAfterInitialization_WithRestTemplate_DoesNotAddDuplicate() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();
        List<ClientHttpRequestInterceptor> existingInterceptors = new ArrayList<>();
        existingInterceptors.add(new PrepaidAuthInterceptor("user", "pass"));
        restTemplate.setInterceptors(existingInterceptors);

        String beanName = "restTemplate";

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        assertEquals(restTemplate, result);

        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        assertEquals(1, interceptors.size());
        assertTrue(interceptors.get(0) instanceof PrepaidAuthInterceptor);
    }

    /**
     * Test post process after initialization with non rest template returns unmodified.
     */
    @Test
    void testPostProcessAfterInitialization_WithNonRestTemplate_ReturnsUnmodified() {
        // Arrange
        String nonRestTemplateBean = "someString";
        String beanName = "stringBean";

        // Act
        Object result = registrar.postProcessAfterInitialization(nonRestTemplateBean, beanName);

        // Assert
        assertNotNull(result);
        assertEquals(nonRestTemplateBean, result);
    }

    /**
     * Test post process after initialization with null returns null.
     */
    @Test
    void testPostProcessAfterInitialization_WithNull_ReturnsNull() {
        // Arrange
        String beanName = "nullBean";

        // Act
        Object result = registrar.postProcessAfterInitialization(null, beanName);

        // Assert
        assertNull(result);
    }

    /**
     * Test post process after initialization with rest template with existing interceptors.
     */
    @Test
    void testPostProcessAfterInitialization_WithRestTemplateWithExistingInterceptors() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();
        List<ClientHttpRequestInterceptor> existingInterceptors = new ArrayList<>();
        ClientHttpRequestInterceptor otherInterceptor = (request, body, execution) -> execution.execute(request, body);
        existingInterceptors.add(otherInterceptor);
        restTemplate.setInterceptors(existingInterceptors);

        String beanName = "restTemplate";

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        assertEquals(2, interceptors.size());
        assertEquals(otherInterceptor, interceptors.get(0));
        assertTrue(interceptors.get(1) instanceof PrepaidAuthInterceptor);
    }

    /**
     * Test post process after initialization with empty bean name.
     */
    @Test
    void testPostProcessAfterInitialization_WithEmptyBeanName() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();
        String beanName = "";

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        assertEquals(restTemplate, result);
        assertEquals(1, restTemplate.getInterceptors().size());
    }

    /**
     * Test post process after initialization with null bean name.
     */
    @Test
    void testPostProcessAfterInitialization_WithNullBeanName() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, null);

        // Assert
        assertNotNull(result);
        assertEquals(restTemplate, result);
        assertEquals(1, restTemplate.getInterceptors().size());
    }

    /**
     * Test post process after initialization with default credentials.
     */
    @Test
    void testPostProcessAfterInitialization_WithDefaultCredentials() {
        // Arrange
        PrepaidAuthInterceptorRegistrar registrarWithDefaults = new PrepaidAuthInterceptorRegistrar();
        // No establecemos username ni password, debería usar valores por defecto
        RestTemplate restTemplate = new RestTemplate();
        String beanName = "restTemplate";

        // Act
        Object result = registrarWithDefaults.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        assertEquals(restTemplate, result);
        assertEquals(1, restTemplate.getInterceptors().size());
    }

    /**
     * Test post process after initialization preserves existing interceptor order.
     */
    @Test
    void testPostProcessAfterInitialization_PreservesExistingInterceptorOrder() {
        // Arrange
        RestTemplate restTemplate = new RestTemplate();
        List<ClientHttpRequestInterceptor> existingInterceptors = new ArrayList<>();

        ClientHttpRequestInterceptor interceptor1 = (request, body, execution) -> execution.execute(request, body);
        ClientHttpRequestInterceptor interceptor2 = (request, body, execution) -> execution.execute(request, body);

        existingInterceptors.add(interceptor1);
        existingInterceptors.add(interceptor2);
        restTemplate.setInterceptors(existingInterceptors);

        String beanName = "restTemplate";

        // Act
        Object result = registrar.postProcessAfterInitialization(restTemplate, beanName);

        // Assert
        assertNotNull(result);
        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        assertEquals(3, interceptors.size());
        assertEquals(interceptor1, interceptors.get(0));
        assertEquals(interceptor2, interceptors.get(1));
        assertTrue(interceptors.get(2) instanceof PrepaidAuthInterceptor);
    }
}
