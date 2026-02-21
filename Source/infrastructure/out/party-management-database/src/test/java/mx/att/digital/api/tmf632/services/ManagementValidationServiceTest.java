package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The type Management validation service test.
 */
class ManagementValidationServiceTest {

  private final ManagementValidationService svc = new ManagementValidationService();

    /**
     * Validate individual null throws.
     */
    @Test
  void validateIndividual_null_throws() {
    assertThrows(IllegalArgumentException.class, () -> svc.validateIndividual(null));
  }

    /**
     * Validate individual empty gender throws.
     */
    @Test
  void validateIndividual_empty_gender_throws() {
    IndividualDomain d = new IndividualDomain();
    d.setGender("");
    assertThrows(IllegalArgumentException.class, () -> svc.validateIndividual(d));
  }

    /**
     * Validate individual ok.
     */
    @Test
  void validateIndividual_ok() {
    IndividualDomain d = new IndividualDomain();
    d.setGender("male");
    assertDoesNotThrow(() -> svc.validateIndividual(d));
  }
}
