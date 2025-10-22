package mx.att.digital.api.tmf632.error.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExternalSystemErrorMoreTest {

  @Test
  void ctor_with_message_sets_message() {
    ExternalSystemError ex = new ExternalSystemError("boom");
    assertEquals("boom", ex.getMessage());
    assertNull(ex.getCause());
  }

  @Test
  void ctor_with_json_exception_sets_cause() {
    JsonProcessingException cause = new JsonProcessingException("bad json"){};
    ExternalSystemError ex = new ExternalSystemError(cause);
    assertSame(cause, ex.getCause());
  }
}
