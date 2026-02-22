package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The type Result code from code test.
 */
class ResultCodeFromCodeTest {

    /**
     * From code returns successful for zero.
     */
    @Test
  void fromCode_returns_successful_for_zero() {
    assertEquals(ResultCode.SUCCESSFUL, ResultCode.fromCode(0));
  }

    /**
     * From code unknown throws.
     */
    @Test
  void fromCode_unknown_throws() {
    assertThrows(IllegalArgumentException.class, () -> ResultCode.fromCode(999));
  }

    /**
     * From message returns successful for exitoso.
     */
    @Test
  void fromMessage_returns_successful_for_exitoso() {
    assertEquals(ResultCode.SUCCESSFUL, ResultCode.fromMessage("Exitoso"));
  }
}
