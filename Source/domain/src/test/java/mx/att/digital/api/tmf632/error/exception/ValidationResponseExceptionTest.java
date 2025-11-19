package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ValidationResponseExceptionTest {

  @Test
  void simple_constructor_sets_fields_and_message() {
    ValidationResponseException ex =
        new ValidationResponseException("400", "Bad data", "Missing name");

    assertEquals("400", ex.getCode());
    assertEquals("Bad data", ex.getReason());
    assertEquals("Missing name", ex.getDetails());
    // message propagated to RuntimeException via super(reason)
    assertEquals("Bad data", ex.getMessage());
  }

  @Test
  void nullPointer_constructor_preserves_cause_and_fields() {
    NullPointerException npe = new NullPointerException("root");

    ValidationResponseException ex =
        new ValidationResponseException("422", "Null field", "customerId was null", npe);

    assertEquals("422", ex.getCode());
    assertEquals("Null field", ex.getReason());
    assertEquals("customerId was null", ex.getDetails());
    // RuntimeException message should still be the reason
    assertEquals("Null field", ex.getMessage());
    assertSame(npe, ex.getCause());
  }

  @Test
  void reflectiveOperation_constructor_preserves_cause_and_fields() {
    ReflectiveOperationException roe =
        new ReflectiveOperationException("reflection failed");

    ValidationResponseException ex =
        new ValidationResponseException("500", "Reflection error", "getter not accessible", roe);

    assertEquals("500", ex.getCode());
    assertEquals("Reflection error", ex.getReason());
    assertEquals("getter not accessible", ex.getDetails());
    assertEquals("Reflection error", ex.getMessage());
    assertSame(roe, ex.getCause());
  }
}
