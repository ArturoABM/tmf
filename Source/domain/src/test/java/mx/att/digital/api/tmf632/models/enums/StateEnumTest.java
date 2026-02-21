package mx.att.digital.api.tmf632.models.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type State enum test.
 */
class StateEnumTest {
    /**
     * Value of and values work.
     */
    @Test
  void valueOf_and_values_work() {
    assertEquals(State.CREATED, State.valueOf("CREATED"));
    assertTrue(State.values().length >= 4);
  }
}
