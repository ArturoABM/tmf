package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.ExternalReference;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualStateTypeDomain;
import mx.att.digital.api.tmf632.models.Organization;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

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
    assertEquals(2, dto.getContactMedium().size());

    assertNotNull(dto.getCharacteristic());
    assertEquals(1, dto.getCharacteristic().size());
    Map<String, Object> platformChar = dto.getCharacteristic().get(0);
    assertEquals("platform", platformChar.get("name"));
    assertNotNull(platformChar.get("value"));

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
    assertEquals("0", dto.getStatus());

    assertNotNull(dto.getExternalReference());
    assertEquals(1, dto.getExternalReference().size());
    ExternalReference er = dto.getExternalReference().get(0);
    assertEquals("partyId", er.getExternalIdentifierType());
    assertEquals("amdocs", er.getOwner());
    assertTrue(er.getId().startsWith("AMD-"));

    assertFalse(dto.getIsLegalEntity());
    assertEquals(dto.getName(), dto.getTradingName());

    assertNotNull(dto.getContactMedium());
    assertFalse(dto.getContactMedium().isEmpty());
    assertNotNull(dto.getCharacteristic());
    assertFalse(dto.getCharacteristic().isEmpty());

    assertNotNull(dto.getExistsDuring());
    assertNotNull(dto.getExistsDuring().getStartDateTime());
    assertNotNull(dto.getExistsDuring().getEndDateTime());
  }

  @Test
  void privateHelpers_coverAdditionalBranches() throws Exception {
    class Dummy {
      private String code = "ABC123";
      public String getName() { return "ViaGetter"; }
      public boolean isActive() { return true; }
      public boolean valid = false;
    }

    Dummy dummy = new Dummy();

    // getString(Object, String...)
    Method getString = PartyResponseAdapter.class
        .getDeclaredMethod("getString", Object.class, String[].class);
    getString.setAccessible(true);

    String byGetter = (String) getString.invoke(null, dummy, new String[]{"name"});
    assertEquals("ViaGetter", byGetter);

    String byField = (String) getString.invoke(null, dummy, new String[]{"code"});
    assertEquals("ABC123", byField);

    String missing = (String) getString.invoke(null, dummy, new String[]{"unknown"});
    assertNull(missing);

    // getBoolean(Object, String...)
    Method getBoolean = PartyResponseAdapter.class
        .getDeclaredMethod("getBoolean", Object.class, String[].class);
    getBoolean.setAccessible(true);

    Boolean active = (Boolean) getBoolean.invoke(null, dummy, new String[]{"active"});
    assertEquals(Boolean.TRUE, active);

    Boolean fromField = (Boolean) getBoolean.invoke(null, dummy, new String[]{"valid"});
    assertEquals(Boolean.FALSE, fromField);

    Boolean none = (Boolean) getBoolean.invoke(null, dummy, new String[]{"nope"});
    assertNull(none);

    // derivePlatformFromId(String)
    Method derive = PartyResponseAdapter.class
        .getDeclaredMethod("derivePlatformFromId", String.class);
    derive.setAccessible(true);

    String pNull = (String) derive.invoke(null, new Object[]{ null });
    assertEquals("postpaid", pNull);

    String pEven = (String) derive.invoke(null, "ID-100");
    assertNotNull(pEven);

    // buildExternalRefs(String, String)
    Method buildRefs = PartyResponseAdapter.class
        .getDeclaredMethod("buildExternalRefs", String.class, String.class);
    buildRefs.setAccessible(true);

    @SuppressWarnings("unchecked")
    List<ExternalReference> refs =
        (List<ExternalReference>) buildRefs.invoke(null, "postpaid", "12345");

    assertNotNull(refs);
    assertEquals(1, refs.size());
    ExternalReference ref = refs.get(0);
    assertEquals("partyId", ref.getExternalIdentifierType());
    assertEquals("amdocs", ref.getOwner());
    assertEquals("AMD-12345", ref.getId());
  }
}
