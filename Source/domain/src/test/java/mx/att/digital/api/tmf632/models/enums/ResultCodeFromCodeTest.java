package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResultCodeFromCodeTest {

  @Test
  void fromCode_returns_successful_for_zero() {
    assertEquals(ResultCode.SUCCESSFUL, ResultCode.fromCode(0));
  }

  @Test
  void fromCode_unknown_throws() {
    assertThrows(IllegalArgumentException.class, () -> ResultCode.fromCode(999));
  }

  @Test
  void fromMessage_returns_successful_for_exitoso() {
    assertEquals(ResultCode.SUCCESSFUL, ResultCode.fromMessage("Exitoso"));
  }
}
