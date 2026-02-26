package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConsentTest {

    @Test
    void defaultValuesAreNull() {
        Consent consent = new Consent();
        assertNull(consent.getConsentId(),   "consentId should start null");
        assertNull(consent.getConsentType(), "consentType should start null");
        assertNull(consent.getStatus(),      "status should start null");
        assertNull(consent.getCreatedAt(),   "createdAt should start null");
        assertNull(consent.getUpdatedAt(),   "updatedAt should start null");
    }

    @Test
    void gettersAndSettersWork() {
        Consent consent = new Consent();

        consent.setConsentId("ID123");
        consent.setConsentType("email");
        consent.setStatus("active");
        consent.setCreatedAt("2023-06-01T12:00:00Z");
        consent.setUpdatedAt("2023-06-02T15:30:00Z");

        assertEquals("ID123",                    consent.getConsentId());
        assertEquals("email",                    consent.getConsentType());
        assertEquals("active",                   consent.getStatus());
        assertEquals("2023-06-01T12:00:00Z",     consent.getCreatedAt());
        assertEquals("2023-06-02T15:30:00Z",     consent.getUpdatedAt());
    }
}
