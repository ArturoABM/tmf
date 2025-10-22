package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationResponseExceptionTest {

  @Test
  void simple_constructor_sets_fields_and_message() {
    ValidationResponseException ex = new ValidationResponseException("400", "Bad data", "Missing name");
    assertEquals("400", ex.getCode());
    assertEquals("Bad data", ex.getReason());
    assertEquals("Missing name", ex.getDetails());
    // message propagated to RuntimeException via super(reason)
    assertEquals("Bad data", ex.getMessage());
  }
}
