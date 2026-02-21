package mx.att.digital.api.tmf632.errors;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceNotFoundExceptionTest {

  @Test
  void constructor_setsMessage() {
    ResourceNotFoundException ex = new ResourceNotFoundException("ORG-001 not found");

    assertEquals("ORG-001 not found", ex.getMessage());
    assertTrue(ex instanceof RuntimeException);
  }
}
