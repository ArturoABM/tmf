package mx.att.digital.api.tmf632.error.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type External system error more test.
 */
class ExternalSystemErrorMoreTest {

    /**
     * Ctor with message sets message.
     */
    @Test
  void ctor_with_message_sets_message() {
    ExternalSystemError ex = new ExternalSystemError("boom");
    assertEquals("boom", ex.getMessage());
    assertNull(ex.getCause());
  }

    /**
     * Ctor with json exception sets cause.
     */
    @Test
  void ctor_with_json_exception_sets_cause() {
    JsonProcessingException cause = new JsonProcessingException("bad json"){};
    ExternalSystemError ex = new ExternalSystemError(cause);
    assertSame(cause, ex.getCause());
  }
}
