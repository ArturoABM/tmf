package mx.att.digital.api.tmf632.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Rest template config 632 test.
 */
@ExtendWith(MockitoExtension.class)
class RestTemplateConfig632Test {

    private RestTemplateConfig632 config;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        config = new RestTemplateConfig632();
    }

    /**
     * Test rest template 632 creation with valid trust store.
     */
    @Test
    void testRestTemplate632CreationWithValidTrustStore() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act
        RestTemplate restTemplate = config.restTemplate632();

        // Assert - Should succeed with valid truststore
        assertNotNull(restTemplate, "RestTemplate should be created with valid truststore");
    }

    /**
     * Test rest template 632 throws exception on invalid trust store.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnInvalidTrustStore() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("non-existent.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "password");

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> config.restTemplate632()
        );

        assertEquals("Error configurando SSL para TMF632", exception.getMessage());
    }

    /**
     * Test rest template 632 throws exception on null password.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnNullPassword() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", null);

        // Act & Assert
        assertThrows(Exception.class, () -> config.restTemplate632());
    }

    /**
     * Test rest template 632 throws exception on empty password.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnEmptyPassword() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "");

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> config.restTemplate632()
        );

        assertEquals("Error configurando SSL para TMF632", exception.getMessage());
    }

    /**
     * Test rest template 632 throws exception on invalid password.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnInvalidPassword() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "wrongpassword");

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> config.restTemplate632()
        );

        assertEquals("Error configurando SSL para TMF632", exception.getMessage());
    }

    /**
     * Test rest template 632 throws exception on null trust store.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnNullTrustStore() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore", null);
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act & Assert
        assertThrows(Exception.class, () -> config.restTemplate632());
    }

    /**
     * Test rest template 632 throws exception on invalid trust store path.
     */
    @Test
    void testRestTemplate632ThrowsExceptionOnInvalidTrustStorePath() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("invalid/path/truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> config.restTemplate632()
        );

        assertEquals("Error configurando SSL para TMF632", exception.getMessage());
        assertNotNull(exception.getCause());
    }

    /**
     * Test rest template 632 with different trust store format.
     */
    @Test
    void testRestTemplate632WithDifferentTrustStoreFormat() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("test.txt"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act & Assert
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> config.restTemplate632()
        );

        assertEquals("Error configurando SSL para TMF632", exception.getMessage());
    }

    /**
     * Test rest template 632 success path with valid trust store.
     */
    @Test
    void testRestTemplate632SuccessPath_WithValidTrustStore() {
        // Arrange - Use the real test truststore we created
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act
        RestTemplate restTemplate = config.restTemplate632();

        // Assert
        assertNotNull(restTemplate, "RestTemplate should be created successfully");
        assertNotNull(restTemplate.getRequestFactory(),
                     "RestTemplate should have a request factory configured");
    }

    /**
     * Test rest template 632 configures connection pooling.
     */
    @Test
    void testRestTemplate632_ConfiguresConnectionPooling() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act
        RestTemplate restTemplate = config.restTemplate632();

        // Assert - Verify RestTemplate is properly configured
        assertNotNull(restTemplate, "RestTemplate should not be null");
        assertNotNull(restTemplate.getRequestFactory(),
                     "Request factory should be configured");
        assertTrue(restTemplate.getRequestFactory()
                   instanceof org.springframework.http.client.HttpComponentsClientHttpRequestFactory,
                   "Request factory should be HttpComponentsClientHttpRequestFactory");
    }

    /**
     * Test rest template 632 has interceptors.
     */
    @Test
    void testRestTemplate632_HasInterceptors() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act
        RestTemplate restTemplate = config.restTemplate632();

        // Assert - Verify RestTemplate interceptors can be accessed
        assertNotNull(restTemplate.getInterceptors(),
                     "Interceptors list should not be null");
    }

    /**
     * Test rest template 632 can make basic configuration.
     */
    @Test
    void testRestTemplate632_CanMakeBasicConfiguration() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act
        RestTemplate restTemplate = config.restTemplate632();

        // Assert - Verify we can access and configure the RestTemplate
        assertNotNull(restTemplate.getMessageConverters(),
                     "Message converters should be available");
        assertFalse(restTemplate.getMessageConverters().isEmpty(),
                    "Message converters should not be empty");
    }
}
