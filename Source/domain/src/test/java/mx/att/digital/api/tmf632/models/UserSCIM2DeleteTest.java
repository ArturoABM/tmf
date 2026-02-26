package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserSCIM2DeleteTest {

    @Test
    void defaultConstructor_allFieldsNull() {
        UserSCIM2Delete dto = new UserSCIM2Delete();
        assertNull(dto.getUserId(),   "userId should start null");
        assertNull(dto.getDeleted(),  "deleted should start null");
    }

    @Test
    void gettersAndSetters_workAsExpected() {
        UserSCIM2Delete dto = new UserSCIM2Delete();
        dto.setUserId("U123");
        dto.setDeleted(Boolean.TRUE);

        assertEquals("U123", dto.getUserId());
        assertTrue(dto.getDeleted());
    }
}
