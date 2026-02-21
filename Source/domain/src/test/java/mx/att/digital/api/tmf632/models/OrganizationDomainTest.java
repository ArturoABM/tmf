package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Organization domain test.
 */
class OrganizationDomainTest {

  /**
   * Builder and getters.
   */
  @Test
  void builder_and_getters() {
    OrganizationDomain d = OrganizationDomain.builder()
        .id("ID1")
        .type("Organization")
        .baseType("Base")
        .name("Acme")
        .status("ACTIVE")
        .isLegalEntity(true)
        .build();

    assertEquals("ID1", d.getId());
    assertEquals("Organization", d.getType());
    assertEquals("Base", d.getBaseType());
    assertEquals("Acme", d.getName());
    assertEquals("ACTIVE", d.getStatus());
    assertTrue(d.isLegalEntity());
  }
}
