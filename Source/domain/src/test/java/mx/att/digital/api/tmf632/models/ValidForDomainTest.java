package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidForDomainTest {

    @Test
    void defaultValuesAreNull() {
        ValidForDomain vfd = new ValidForDomain();
        assertNull(vfd.getStartDateTime(), "startDateTime should start null");
        assertNull(vfd.getEndtDateTime(),  "endtDateTime should start null");
    }

    @Test
    void gettersAndSettersWork() {
        ValidForDomain vfd = new ValidForDomain();
        vfd.setStartDateTime("2023-07-01T12:00:00Z");
        vfd.setEndtDateTime("2023-07-01T13:00:00Z");

        assertEquals("2023-07-01T12:00:00Z", vfd.getStartDateTime());
        assertEquals("2023-07-01T13:00:00Z", vfd.getEndtDateTime());
    }
}
