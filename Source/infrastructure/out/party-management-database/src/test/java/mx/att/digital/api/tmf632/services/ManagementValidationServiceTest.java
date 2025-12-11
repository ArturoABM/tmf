package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ManagementValidationServiceTest {

  private final ManagementValidationService svc = new ManagementValidationService();

  @Test
  void validateIndividual_null_throws() {
    assertThrows(IllegalArgumentException.class, () -> svc.validateIndividual(null));
  }

  @Test
  void validateIndividual_empty_gender_throws() {
    IndividualDomain d = new IndividualDomain();
    d.setGender("");
    assertThrows(IllegalArgumentException.class, () -> svc.validateIndividual(d));
  }

  @Test
  void validateIndividual_ok() {
    IndividualDomain d = new IndividualDomain();
    d.setGender("male");
    assertDoesNotThrow(() -> svc.validateIndividual(d));
  }
}
