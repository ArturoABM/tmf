package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The type Individual state type domain test.
 */
class IndividualStateTypeDomainTest {

  /**
   * From value success cases.
   */
  @Test
  void fromValue_success_cases() {
    assertEquals(IndividualStateTypeDomain.INITIALIZED, IndividualStateTypeDomain.fromValue("initialized"));
    assertEquals(IndividualStateTypeDomain.VALIDATED, IndividualStateTypeDomain.fromValue("validated"));
    assertEquals(IndividualStateTypeDomain.DECEASED, IndividualStateTypeDomain.fromValue("deceased"));
  }

  /**
   * From value unexpected throws.
   */
  @Test
  void fromValue_unexpected_throws() {
    assertThrows(IllegalArgumentException.class, () -> IndividualStateTypeDomain.fromValue("other"));
  }

  /**
   * To string returns value.
   */
  @Test
  void toString_returns_value() {
    assertEquals("initialized", IndividualStateTypeDomain.INITIALIZED.toString());
  }
}
