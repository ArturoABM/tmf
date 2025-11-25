package mx.att.digital.api.tmf632.connectors;

import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerPrepaidConnectorClientTest {

    @Mock
    private RestTemplate restTemplate;

    private CustomerPrepaidConnectorClient client;

    @BeforeEach
    void setUp() {
        client = new CustomerPrepaidConnectorClient(restTemplate);
        client.setBaseUrl("https://test-prepaid.com");
        client.setPath("/v1/customer");
        client.setUsername("testuser");
        client.setPassword("testpass");
    }

    @Test
    void retrieveIndividual_successfulResponse_returnsIndividualWithName() {
        // Arrange
        String responseBody = "{\"customer\": {\"name\": \"Juan Perez\",\"id\": \"12345\"}}";
        ResponseEntity<String> response = new ResponseEntity<>(responseBody, HttpStatus.OK);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act
        IndividualDomain result = client.retrieveIndividual("12345");

        // Assert
        assertNotNull(result);
        assertEquals("12345", result.getId());
        assertEquals("Juan Perez", result.getName());
    }

    @Test
    void retrieveIndividual_emptyResponse_returnsIndividualWithIdOnly() {
        // Arrange
        ResponseEntity<String> response = new ResponseEntity<>("", HttpStatus.OK);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act
        IndividualDomain result = client.retrieveIndividual("12345");

        // Assert
        assertNotNull(result);
        assertEquals("12345", result.getId());
        assertNull(result.getName());
    }

    @Test
    void retrieveIndividual_jsonWithoutCustomerNode_returnsIndividualWithName() {
        // Arrange
        String responseBody = "{\"name\": \"Maria Garcia\",\"id\": \"67890\"}";
        ResponseEntity<String> response = new ResponseEntity<>(responseBody, HttpStatus.OK);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act
        IndividualDomain result = client.retrieveIndividual("67890");

        // Assert
        assertNotNull(result);
        assertEquals("67890", result.getId());
        assertEquals("Maria Garcia", result.getName());
    }

    @Test
    void retrieveIndividual_connectionError_throwsConnectorRequestException() {
        // Arrange
        when(restTemplate.getForEntity(anyString(), eq(String.class)))
            .thenThrow(new RuntimeException("Connection failed"));

        // Act & Assert
        assertThrows(ConnectorRequestException.class, () -> {
            client.retrieveIndividual("12345");
        });
    }

    @Test
    void retrieveIndividual_non2xxResponse_throwsConnectorRequestException() {
        // Arrange
        ResponseEntity<String> response = new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act & Assert
        assertThrows(ConnectorRequestException.class, () -> {
            client.retrieveIndividual("12345");
        });
    }

    @Test
    void retrieveIndividual_missingConfiguration_returnsIndividualWithIdOnly() {
        // Arrange
        client.setBaseUrl("");
        client.setPath("");

        // Act
        IndividualDomain result = client.retrieveIndividual("12345");

        // Assert
        assertNotNull(result);
        assertEquals("12345", result.getId());
        assertNull(result.getName());
    }

    @Test
    void retrieveIndividual_invalidJson_returnsIndividualWithIdOnly() {
        // Arrange
        String responseBody = "invalid json {";
        ResponseEntity<String> response = new ResponseEntity<>(responseBody, HttpStatus.OK);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act
        IndividualDomain result = client.retrieveIndividual("12345");

        // Assert
        assertNotNull(result);
        assertEquals("12345", result.getId());
        assertNull(result.getName());
    }

    @Test
    void retrieveIndividual_nameInDifferentField_returnsIndividualWithName() {
        // Arrange
        String responseBody = "{\"customer\": {\"fullName\": \"Carlos Lopez\",\"customerName\": \"Another Name\",\"id\": \"11111\"}}";
        ResponseEntity<String> response = new ResponseEntity<>(responseBody, HttpStatus.OK);
        
        when(restTemplate.getForEntity(anyString(), eq(String.class))).thenReturn(response);

        // Act
        IndividualDomain result = client.retrieveIndividual("11111");

        // Assert
        assertNotNull(result);
        assertEquals("11111", result.getId());
        assertEquals("Carlos Lopez", result.getName());
    }

    @Test
    void retrieveOrganization_returnsOrganizationDomain() {
        // Act
        OrganizationDomain result = client.retrieveOrganization("ORG-001");

        // Assert - CAMBIADO: ahora espera OrganizationDomain, no null
        assertNotNull(result);
        assertEquals("ORG-001", result.getId());
    }

    @Test
    void retrieveOrganization_withConfiguration_returnsOrganizationDomain() {
        // Act
        OrganizationDomain result = client.retrieveOrganization("12345");

        // Assert
        assertNotNull(result);
        assertEquals("12345", result.getId());
    }

    @Test
    void buildObjectId_withNumericId_returnsFormattedObjectId() {
        // Act
        String result = client.buildObjectId("123456");

        // Assert
        assertEquals("1-2-3-456", result);
    }

    @Test
    void buildObjectId_withShortNumericId_returnsFormattedObjectId() {
        // Act
        String result = client.buildObjectId("12");

        // Assert
        assertEquals("1-2-0-0", result);
    }

    @Test
    void buildObjectId_withAlreadyFormattedId_returnsSameId() {
        // Act
        String result = client.buildObjectId("1-2-3-456");

        // Assert
        assertEquals("1-2-3-456", result);
    }

    @Test
    void buildObjectId_withColonId_returnsSameId() {
        // Act
        String result = client.buildObjectId("1:2:3:456");

        // Assert
        assertEquals("1:2:3:456", result);
    }

    @Test
    void buildObjectId_withNonNumericId_returnsSameId() {
        // Act
        String result = client.buildObjectId("ABC123");

        // Assert
        assertEquals("ABC123", result);
    }

    @Test
    void buildObjectId_withNullId_returnsNull() {
        // Act
        String result = client.buildObjectId(null);

        // Assert
        assertNull(result);
    }

    @Test
    void normalizeId_withColons_replacesWithDashes() {
        // Act
        String result = client.normalizeId("1:2:3:456");

        // Assert
        assertEquals("1-2-3-456", result);
    }

    @Test
    void normalizeId_withoutColons_returnsSameId() {
        // Act
        String result = client.normalizeId("123456");

        // Assert
        assertEquals("123456", result);
    }

    @Test
    void normalizeId_withNull_returnsNull() {
        // Act
        String result = client.normalizeId(null);

        // Assert
        assertNull(result);
    }
}