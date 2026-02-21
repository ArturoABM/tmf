package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Nota: no sobreescribimos getStatus() porque en el dominio puede ser un tipo enum/clase
 * (no String). El adapter convierte a String via toString() si existe, o lo deja nulo.
 */
class PartyResponseAdapterUnitTest {

    /**
     * The Adapter.
     */
    PartyResponseAdapter adapter = new PartyResponseAdapter();

    /**
     * Individual maps tmf fields and external reference.
     */
    @Test
  void individual_maps_tmf_fields_and_external_reference(){
    IndividualDomain dom = new IndividualDomain(){
      public String getId(){ return "ID1"; }
      public String getName(){ return "Juan Perez"; }
    };
    Individual dto = adapter.toIndividualDto(dom, "postpaid");
    assertEquals("ID1", dto.getId());
    assertEquals("Individual", dto.getType());
    assertEquals("Party", dto.getBaseType());
    assertNotNull(dto.getSchemaLocation());
    assertTrue(dto.getHref().contains("ID1"));
    assertNotNull(dto.getCharacteristic());
    assertEquals(1, dto.getExternalReference().size());
    assertEquals("amdocs", dto.getExternalReference().get(0).getOwner());
  }

    /**
     * Organization maps tmf fields and external reference.
     */
    @Test
  void organization_maps_tmf_fields_and_external_reference(){
    OrganizationDomain dom = new OrganizationDomain(){
      public String getId(){ return "ORG9"; }
      public String getName(){ return "ACME"; }
    };
    Organization dto = adapter.toOrganizationDto(dom, "prepaid");
    assertEquals("ORG9", dto.getId());
    assertEquals("Organization", dto.getType());
    assertEquals("Party", dto.getBaseType());
    assertNotNull(dto.getSchemaLocation());
    assertTrue(dto.getHref().contains("ORG9"));
    assertNotNull(dto.getCharacteristic());
    assertEquals(1, dto.getExternalReference().size());
    assertEquals("matrixx", dto.getExternalReference().get(0).getOwner());
    assertNotNull(dto.getExistsDuring());
  }
}
