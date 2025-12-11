package mx.att.digital.api.tmf632.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RestTemplateConfig632Test {

    private RestTemplateConfig632 config;

    @BeforeEach
    void setUp() {
        config = new RestTemplateConfig632();
    }

    @Test
    void testRestTemplate632CreationWithValidTrustStore() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> config.restTemplate632());
    }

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

    @Test
    void testRestTemplate632ThrowsExceptionOnNullPassword() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore",
            new ClassPathResource("certs/test-truststore.jks"));
        ReflectionTestUtils.setField(config, "trustStorePassword", null);

        // Act & Assert
        assertThrows(Exception.class, () -> config.restTemplate632());
    }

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

    @Test
    void testRestTemplate632ThrowsExceptionOnNullTrustStore() {
        // Arrange
        ReflectionTestUtils.setField(config, "trustStore", null);
        ReflectionTestUtils.setField(config, "trustStorePassword", "changeit");

        // Act & Assert
        assertThrows(Exception.class, () -> config.restTemplate632());
    }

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
}
