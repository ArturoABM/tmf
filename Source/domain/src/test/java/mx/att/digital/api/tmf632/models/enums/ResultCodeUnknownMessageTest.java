package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The type Result code unknown message test.
 */
class ResultCodeUnknownMessageTest {
    /**
     * From message unknown throws.
     */
    @Test
  void fromMessage_unknown_throws() {
    assertThrows(IllegalArgumentException.class, () -> ResultCode.fromMessage("___unknown___"));
  }
}
