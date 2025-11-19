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
 * Pruebas para CustomerPostpaidConnectorClient.
 *
 * Usa RestTemplate mockeado para no depender del conector real.
 */
class CustomerPostpaidConnectorClientTest {

  private CustomerPostpaidConnectorClient buildClientWithMock(RestTemplate restTemplate) {
    CustomerPostpaidConnectorClient client = new CustomerPostpaidConnectorClient(restTemplate);
    ReflectionTestUtils.setField(client, "baseUrl", "http://dummy");
    ReflectionTestUtils.setField(client, "path", "/v1/customer");
    ReflectionTestUtils.setField(client, "username", "user");
    ReflectionTestUtils.setField(client, "password", "pass");
    return client;
  }

  @Test
  void retrieveIndividual_andOrganization_happyPath_mapsBasicFields() throws Exception {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPostpaidConnectorClient client = buildClientWithMock(restTemplate);

    // Simulamos respuesta del conector postpaid (similar a tu stub)
    ObjectMapper mapper = new ObjectMapper();
    String json = "{ \"customer\": { " +
        "\"customerId\": \"186191396\", " +
        "\"fullName\": \"Juan Pérez\", " +
        "\"organization\": { \"organizationId\": \"ORG-001\", \"name\": \"Mi Empresa\" }" +
        "} }";

    JsonNode body = mapper.readTree(json);

    when(restTemplate.exchange(
        anyString(),
        eq(HttpMethod.GET),
        any(HttpEntity.class),
        eq(JsonNode.class))
    ).thenReturn(ResponseEntity.ok(body));

    // Verificamos mapeo Individual
    IndividualDomain ind = client.retrieveIndividual("186191396");
    assertNotNull(ind);
    assertEquals("186191396", ind.getId());
    assertEquals("Juan Pérez", ind.getName());

    // Verificamos mapeo Organization
    OrganizationDomain org = client.retrieveOrganization("186191396");
    assertNotNull(org);
    assertEquals("ORG-001", org.getId());
    assertEquals("Mi Empresa", org.getName());
    assertEquals("active", org.getStatus());
    assertTrue(org.isLegalEntity());
  }

  @Test
  void retrieveIndividual_connectorFailure_throwsConnectorRequestException() {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPostpaidConnectorClient client = buildClientWithMock(restTemplate);

    when(restTemplate.exchange(
        anyString(),
        eq(HttpMethod.GET),
        any(HttpEntity.class),
        eq(JsonNode.class))
    ).thenThrow(new RuntimeException("Simulated connector failure"));

    assertThrows(
        ConnectorRequestException.class,
        () -> client.retrieveIndividual("186191396")
    );
  }

  @Test
  void retrieveOrganization_connectorFailure_throwsConnectorRequestException() {
    RestTemplate restTemplate = mock(RestTemplate.class);
    CustomerPostpaidConnectorClient client = buildClientWithMock(restTemplate);

    when(restTemplate.exchange(
        anyString(),
        eq(HttpMethod.GET),
        any(HttpEntity.class),
        eq(JsonNode.class))
    ).thenThrow(new RuntimeException("Simulated connector failure"));

    assertThrows(
        ConnectorRequestException.class,
        () -> client.retrieveOrganization("186191396")
    );
  }
}
