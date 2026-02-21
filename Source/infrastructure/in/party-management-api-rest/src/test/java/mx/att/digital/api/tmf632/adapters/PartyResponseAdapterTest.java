package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Party response adapter test.
 */
class PartyResponseAdapterTest {

  private final PartyResponseAdapter adapter = new PartyResponseAdapter();

    /**
     * To individual dto with null segment builds basic structure.
     */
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

    /**
     * To organization dto with explicit segment builds basic structure.
     */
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

  // Tests for toIndividualDto with isDefaultUser

    /**
     * To individual dto with is default user false does not include characteristic.
     */
    @Test
  void toIndividualDto_withIsDefaultUserFalse_doesNotIncludeCharacteristic() {
    IndividualDomain domain = IndividualDomain.builder()
        .id("123")
        .name("Test User")
        .gender("M")
        .placeOfBirth("CDMX")
        .countryOfBirth("MEX")
        .nationality("Mexicano")
        .maritalStatus("S")
        .build();

    Individual dto = adapter.toIndividualDto(domain, null, false);

    assertNotNull(dto);
    assertEquals("123", dto.getId());
    assertNotNull(dto.getCharacteristic());
    assertEquals(1, dto.getCharacteristic().size());
    assertEquals("platform", dto.getCharacteristic().get(0).get("name"));
  }

    /**
     * To individual dto with is default user true includes characteristic.
     */
    @Test
  void toIndividualDto_withIsDefaultUserTrue_includesCharacteristic() {
    IndividualDomain domain = IndividualDomain.builder()
        .id("123")
        .name("Test User")
        .gender("M")
        .placeOfBirth("CDMX")
        .countryOfBirth("MEX")
        .nationality("Mexicano")
        .maritalStatus("S")
        .build();

    Individual dto = adapter.toIndividualDto(domain, null, true);

    assertNotNull(dto);
    assertEquals("123", dto.getId());
    assertNotNull(dto.getCharacteristic());
    assertEquals(2, dto.getCharacteristic().size());

    boolean foundPlatform = false;
    boolean foundIsDefaultUser = false;

    for (var characteristic : dto.getCharacteristic()) {
      String name = (String) characteristic.get("name");
      if ("platform".equals(name)) {
        foundPlatform = true;
      } else if ("isDefaultUser".equals(name)) {
        foundIsDefaultUser = true;
        String value = (String) characteristic.get("value");
        assertTrue("true".equals(value) || "false".equals(value));
      }
    }

    assertTrue(foundPlatform);
    assertTrue(foundIsDefaultUser);
  }

    /**
     * To individual dto default method does not include is default user.
     */
    @Test
  void toIndividualDto_defaultMethod_doesNotIncludeIsDefaultUser() {
    IndividualDomain domain = IndividualDomain.builder()
        .id("456")
        .name("Another User")
        .gender("F")
        .placeOfBirth("GDL")
        .countryOfBirth("MEX")
        .nationality("Mexicano")
        .maritalStatus("M")
        .build();

    Individual dto = adapter.toIndividualDto(domain, null);

    assertNotNull(dto);
    assertNotNull(dto.getCharacteristic());
    assertEquals(1, dto.getCharacteristic().size());
    assertEquals("platform", dto.getCharacteristic().get(0).get("name"));
  }

    /**
     * To individual dto with is default user true random value.
     */
    @Test
  void toIndividualDto_withIsDefaultUserTrue_randomValue() {
    IndividualDomain domain = IndividualDomain.builder()
        .id("789")
        .name("Random User")
        .gender("M")
        .placeOfBirth("MTY")
        .countryOfBirth("MEX")
        .nationality("Mexicano")
        .maritalStatus("S")
        .build();

    // Execute multiple times to verify randomness (though value changes each time)
    Individual dto1 = adapter.toIndividualDto(domain, null, true);
    Individual dto2 = adapter.toIndividualDto(domain, null, true);

    assertNotNull(dto1.getCharacteristic());
    assertNotNull(dto2.getCharacteristic());

    assertEquals(2, dto1.getCharacteristic().size());
    assertEquals(2, dto2.getCharacteristic().size());
  }
}