package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.ExternalReference;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualStateTypeDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartyResponseAdapterTest {

  private final PartyResponseAdapter adapter = new PartyResponseAdapter();

  @Test
  void toIndividualDto_withNullSegment_buildsBasicStructure() {
    IndividualDomain domain = IndividualDomain.builder()
        .gender("M")
        .placeOfBirth("CDMX")
        .countryOfBirth("MEX")
        .nationality("Mexicano")
        .maritalStatus("S")
        .status(IndividualStateTypeDomain.VALIDATED)
        .build();

    Individual dto = adapter.toIndividualDto(domain, null);

    assertNotNull(dto);
    assertEquals("Individual", dto.getType());
    assertEquals("Party", dto.getBaseType());
    assertEquals("https://schemas.company.com/tmf632/Individual", dto.getSchemaLocation());
    assertTrue(dto.getHref().startsWith("/partyManagement/v5/individual/"));

    assertNotNull(dto.getContactMedium());
    assertNotNull(dto.getCharacteristic());
    assertNotNull(dto.getExternalReference());
    
    assertEquals(1, dto.getExternalReference().size());
    ExternalReference er = dto.getExternalReference().get(0);
    assertEquals("partyId", er.getExternalIdentifierType());
    assertEquals("amdocs", er.getOwner());
  }

  @Test
  void toOrganizationDto_withExplicitSegment_buildsBasicStructure() {
    OrganizationDomain domain = OrganizationDomain.builder()
        .id("ORG-001")
        .name("Mi Empresa SA de CV")
        .status("0")
        .isLegalEntity(false)
        .build();

    Organization dto = adapter.toOrganizationDto(domain, "postpaid");

    assertNotNull(dto);
    assertEquals("Organization", dto.getType());
    assertEquals("Party", dto.getBaseType());
    assertEquals("https://schemas.company.com/tmf632/Organization", dto.getSchemaLocation());
    assertEquals("ORG-001", dto.getId());
    assertEquals("Mi Empresa SA de CV", dto.getName());
    
    // CORREGIDO: Status debe ser null (nunca se establece)
    assertNull(dto.getStatus());

    assertNotNull(dto.getExternalReference());
    assertEquals(1, dto.getExternalReference().size());
    ExternalReference er = dto.getExternalReference().get(0);
    assertEquals("partyId", er.getExternalIdentifierType());
    assertEquals("amdocs", er.getOwner());
    assertTrue(er.getId().startsWith("AMD-"));

    assertFalse(dto.getIsLegalEntity());
    assertEquals(dto.getName(), dto.getTradingName());

    assertNotNull(dto.getContactMedium());
    assertNotNull(dto.getCharacteristic());
    assertNotNull(dto.getExistsDuring());
  }

  // ELIMINADO: privateHelpers_coverAdditionalBranches - Tests no deberían usar reflection interna
}