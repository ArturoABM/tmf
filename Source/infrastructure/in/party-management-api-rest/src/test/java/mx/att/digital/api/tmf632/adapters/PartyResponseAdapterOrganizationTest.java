package mx.att.digital.api.tmf632.adapters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The type Party response adapter organization test.
 */
public class PartyResponseAdapterOrganizationTest {

  private final PartyResponseAdapter adapter = new PartyResponseAdapter();

    /**
     * Builds minimal org.
     */
    @Test
  @DisplayName("Organization: setea mínimos TMF y construye href")
  void builds_minimal_org() {
    OrganizationDomain domain = mock(OrganizationDomain.class);
    when(domain.getId()).thenReturn("ORG1");
    when(domain.getName()).thenReturn("ACME");

    Organization dto = adapter.toOrganizationDto(domain, null);
    assertEquals("ORG1", dto.getId());
    assertEquals("/partyManagement/v5/organization/ORG1", dto.getHref());
    assertEquals("Organization", dto.getType());
    assertEquals("Party", dto.getBaseType());
    assertEquals("ACME", dto.getName());
  }

    /**
     * Non empty omits status.
     *
     * @throws Exception the exception
     */
    @Test
  @DisplayName("Organization: NON_EMPTY omite status cuando no viene")
  void non_empty_omits_status() throws Exception {
    OrganizationDomain domain = mock(OrganizationDomain.class);
    when(domain.getId()).thenReturn("ORG1");
    when(domain.getName()).thenReturn("ACME");
    when(domain.getStatus()).thenReturn(null);

    Organization dto = adapter.toOrganizationDto(domain, null);

    // VERIFICAR que status es null antes de la serialización
    assertNull(dto.getStatus(), "Status debe ser null cuando viene null del domain");

    ObjectMapper mapper = new ObjectMapper();
    mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
    mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    String json = mapper.writeValueAsString(dto);
    
    // VERIFICACIÓN CORREGIDA
    assertTrue(json.contains("\"id\":\"ORG1\""), "JSON debe contener id");
    assertTrue(json.contains("\"name\":\"ACME\""), "JSON debe contener name");
    assertFalse(json.contains("\"status\""), "JSON NO debe contener status cuando es null");
  }
}