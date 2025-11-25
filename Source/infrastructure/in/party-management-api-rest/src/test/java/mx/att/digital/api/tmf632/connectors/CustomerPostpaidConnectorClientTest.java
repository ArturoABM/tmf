package mx.att.digital.api.tmf632.connectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CustomerPostpaidConnectorClientTest {

    private RestTemplate restTemplate632;
    private CustomerPostpaidConnectorClient client;

    @BeforeEach
    void setUp() {
        restTemplate632 = mock(RestTemplate.class);
        client = new CustomerPostpaidConnectorClient(restTemplate632);
    }

    @Test
    void testRetrieveIndividual_Success() {
        // Given
        String customerId = "186191396";
        String mockResponse = "{\"customer\":{\"customerId\":\"186191396\",\"type\":\"Individual\",\"fullName\":\"Test User\"},\"code\":\"0\",\"message\":\"SUCCESS\"}";
        
        ResponseEntity<String> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(responseEntity);

        // When
        IndividualDomain result = client.retrieveIndividual(customerId);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getId());
        assertEquals("Test User", result.getName());
    }

    @Test
    void testRetrieveIndividual_NullResponse() {
        // Given
        String customerId = "186191396";
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(ResponseEntity.ok().build()); // Response sin body

        // When
        IndividualDomain result = client.retrieveIndividual(customerId);

        // Then
        assertNull(result);
    }

    @Test
    void testRetrieveIndividual_NonIndividualType() {
        // Given
        String customerId = "186191396";
        String mockResponse = "{\"customer\":{\"customerId\":\"186191396\",\"type\":\"Organization\",\"legalName\":\"Test Corp\"},\"code\":\"0\",\"message\":\"SUCCESS\"}";
        
        ResponseEntity<String> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(responseEntity);

        // When
        IndividualDomain result = client.retrieveIndividual(customerId);

        // Then
        assertNull(result);
    }

    @Test
    void testRetrieveIndividual_HttpError() {
        // Given
        String customerId = "186191396";
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(ResponseEntity.status(500).build());

        // When
        IndividualDomain result = client.retrieveIndividual(customerId);

        // Then
        assertNull(result);
    }

    @Test
    void testRetrieveOrganization_Success() {
        // Given
        String customerId = "186191396";
        String mockResponse = "{\"customer\":{\"customerId\":\"186191396\",\"type\":\"Organization\",\"legalName\":\"Test Corp\"},\"code\":\"0\",\"message\":\"SUCCESS\"}";
        
        ResponseEntity<String> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(responseEntity);

        // When
        OrganizationDomain result = client.retrieveOrganization(customerId);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getId());
        assertEquals("Test Corp", result.getName());
    }

    @Test
    void testRetrieveOrganization_NonOrganizationType() {
        // Given
        String customerId = "186191396";
        String mockResponse = "{\"customer\":{\"customerId\":\"186191396\",\"type\":\"Individual\",\"fullName\":\"Test User\"},\"code\":\"0\",\"message\":\"SUCCESS\"}";
        
        ResponseEntity<String> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate632.exchange(
            anyString(), 
            eq(HttpMethod.GET), 
            any(HttpEntity.class), 
            eq(String.class))
        ).thenReturn(responseEntity);

        // When
        OrganizationDomain result = client.retrieveOrganization(customerId);

        // Then
        assertNull(result);
    }
}