package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ResultCodeUnknownMessageTest {
  @Test
  void fromMessage_unknown_throws() {
    assertThrows(IllegalArgumentException.class, () -> ResultCode.fromMessage("___unknown___"));
  }
}
