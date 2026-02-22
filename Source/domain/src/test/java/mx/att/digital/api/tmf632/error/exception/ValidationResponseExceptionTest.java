package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * The type Validation response exception test.
 */
class ValidationResponseExceptionTest {

    /**
     * Simple constructor sets fields and message.
     */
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

    /**
     * Null pointer constructor preserves cause and fields.
     */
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

    /**
     * Reflective operation constructor preserves cause and fields.
     */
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

    /**
     * Constructor with null code.
     */
    @Test
  void constructor_withNullCode() {
    ValidationResponseException ex =
        new ValidationResponseException(null, "Error", "details");

    assertEquals(null, ex.getCode());
    assertEquals("Error", ex.getReason());
    assertEquals("details", ex.getDetails());
  }

    /**
     * Constructor with empty strings.
     */
    @Test
  void constructor_withEmptyStrings() {
    ValidationResponseException ex =
        new ValidationResponseException("", "", "");

    assertEquals("", ex.getCode());
    assertEquals("", ex.getReason());
    assertEquals("", ex.getDetails());
    assertEquals("", ex.getMessage());
  }

    /**
     * Constructor with null details.
     */
    @Test
  void constructor_withNullDetails() {
    ValidationResponseException ex =
        new ValidationResponseException("400", "Error", null);

    assertEquals("400", ex.getCode());
    assertEquals("Error", ex.getReason());
    assertEquals(null, ex.getDetails());
  }

    /**
     * Constructor with cause and null values.
     */
    @Test
  void constructor_withCause_andNullValues() {
    NullPointerException cause = new NullPointerException("test");
    ValidationResponseException ex =
        new ValidationResponseException(null, null, null, cause);

    assertEquals(null, ex.getCode());
    assertEquals(null, ex.getReason());
    assertEquals(null, ex.getDetails());
    assertSame(cause, ex.getCause());
  }

    /**
     * Constructor with null pointer exception and empty strings.
     */
    @Test
  void constructor_withNullPointerException_andEmptyStrings() {
    NullPointerException npe = new NullPointerException();
    ValidationResponseException ex =
        new ValidationResponseException("", "", "", npe);

    assertEquals("", ex.getCode());
    assertEquals("", ex.getReason());
    assertEquals("", ex.getDetails());
    assertSame(npe, ex.getCause());
  }

    /**
     * Constructor with reflective operation exception and null values.
     */
    @Test
  void constructor_withReflectiveOperationException_andNullValues() {
    ReflectiveOperationException cause = new ReflectiveOperationException("test");
    ValidationResponseException ex =
        new ValidationResponseException(null, null, null, cause);

    assertEquals(null, ex.getCode());
    assertEquals(null, ex.getReason());
    assertEquals(null, ex.getDetails());
    assertSame(cause, ex.getCause());
  }

    /**
     * Constructor with reflective operation exception and empty strings.
     */
    @Test
  void constructor_withReflectiveOperationException_andEmptyStrings() {
    ReflectiveOperationException roe = new ReflectiveOperationException();
    ValidationResponseException ex =
        new ValidationResponseException("", "", "", roe);

    assertEquals("", ex.getCode());
    assertEquals("", ex.getReason());
    assertEquals("", ex.getDetails());
    assertSame(roe, ex.getCause());
  }

    /**
     * Constructor with null reason.
     */
    @Test
  void constructor_withNullReason() {
    ValidationResponseException ex =
        new ValidationResponseException("400", null, "details");

    assertEquals("400", ex.getCode());
    assertEquals(null, ex.getReason());
    assertEquals("details", ex.getDetails());
    assertEquals(null, ex.getMessage());
  }

    /**
     * Constructor with all null values.
     */
    @Test
  void constructor_withAllNullValues() {
    ValidationResponseException ex =
        new ValidationResponseException(null, null, null);

    assertEquals(null, ex.getCode());
    assertEquals(null, ex.getReason());
    assertEquals(null, ex.getDetails());
    assertEquals(null, ex.getMessage());
  }

    /**
     * Constructor with null pointer exception and null reason.
     */
    @Test
  void constructor_withNullPointerException_andNullReason() {
    NullPointerException npe = new NullPointerException();
    ValidationResponseException ex =
        new ValidationResponseException("500", null, "details", npe);

    assertEquals("500", ex.getCode());
    assertEquals(null, ex.getReason());
    assertEquals("details", ex.getDetails());
    assertSame(npe, ex.getCause());
  }

    /**
     * Constructor with reflective operation exception and null details.
     */
    @Test
  void constructor_withReflectiveOperationException_andNullDetails() {
    ReflectiveOperationException roe = new ReflectiveOperationException();
    ValidationResponseException ex =
        new ValidationResponseException("500", "error", null, roe);

    assertEquals("500", ex.getCode());
    assertEquals("error", ex.getReason());
    assertEquals(null, ex.getDetails());
    assertSame(roe, ex.getCause());
  }
}
