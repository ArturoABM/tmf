package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateEnumTest {
  @Test
  void valueOf_and_values_work() {
    assertEquals(State.CREATED, State.valueOf("CREATED"));
    assertTrue(State.values().length >= 4);
  }
}
