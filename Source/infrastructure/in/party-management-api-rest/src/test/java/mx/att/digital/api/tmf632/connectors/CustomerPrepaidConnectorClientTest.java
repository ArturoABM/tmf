package mx.att.digital.api.tmf632.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.att.digital.api.tmf632.errors.ConnectorRequestException;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas para CustomerPrepaidConnectorClient.
 *
 * No llama al conector real: usa RestTemplate mockeado para simular
 * respuestas exitosas y fallos de conexión.
 */
class CustomerPrepaidConnectorClientTest {

  private CustomerPrepaidConnectorClient buildClientWithMock(RestTemplate restTemplate) {
    CustomerPrepaidConnectorClient client = new CustomerPrepaidConnectorClient(restTemplate);
    // Ajustamos campos privados para no depender de @Value en el test
    ReflectionTestUtils.setField(client, "baseUrl", "http://dummy");
    ReflectionTestUtils.setField(client, "path", "/v1/customer");
    ReflectionTestUtils.setField(client, "username", "user");
    ReflectionTestUtils.setField(client, "password", "pass");
    return client;
  }

  @Test
  void retrieveIndividual_happyPath_mapsBasicFields() throws Exception {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPrepaidConnectorClient client = buildClientWithMock(restTemplate);

    // Simulamos respuesta del conector prepaid
    ObjectMapper mapper = new ObjectMapper();
    String json = "{ \"customer\": { \"objectId\": \"0-1-5-147707\", \"fullName\": \"ALTA NUEVE\" } }";
    JsonNode body = mapper.readTree(json);

    when(restTemplate.exchange(
        anyString(),
        eq(HttpMethod.GET),
        any(HttpEntity.class),
        eq(JsonNode.class))
    ).thenReturn(ResponseEntity.ok(body));

    IndividualDomain result = client.retrieveIndividual("0-1-5-147707");

    assertNotNull(result);
    assertEquals("0-1-5-147707", result.getId());
    assertEquals("ALTA NUEVE", result.getName());
  }

  @Test
  void retrieveIndividual_connectorFailure_throwsConnectorRequestException() throws Exception {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPrepaidConnectorClient client = buildClientWithMock(restTemplate);

    // Forzamos una excepción en la llamada al conector
    when(restTemplate.exchange(
        anyString(),
        eq(HttpMethod.GET),
        any(HttpEntity.class),
        eq(JsonNode.class))
    ).thenThrow(new RuntimeException("Simulated connector failure"));

    assertThrows(
        ConnectorRequestException.class,
        () -> client.retrieveIndividual("0-1-5-147707")
    );
  }

  @Test
  void retrieveOrganization_returnsNullBecauseNotImplemented() {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPrepaidConnectorClient client = buildClientWithMock(restTemplate);

    OrganizationDomain result = client.retrieveOrganization("ORG-001");

    // Actualmente el conector prepaid no implementa organización
    assertNull(result);
  }
}
