package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactMediumTest {

    @Test
    void defaultValuesAreNull() {
        ContactMedium cm = new ContactMedium();
        assertNull(cm.getId());
        assertNull(cm.getType());
        assertNull(cm.getPreferred());
        assertNull(cm.getMediumType());
        assertNull(cm.getPhoneNumber());
        assertNull(cm.getEmailAddress());
        assertNull(cm.getValidFor());
        assertNull(cm.getCity());
        assertNull(cm.getPostCode());
        assertNull(cm.getStreet1());
        assertNull(cm.getMediumCharacteristic());
    }

    @Test
    void gettersAndSettersWork() {
        ContactMedium cm = new ContactMedium();

        cm.setId("ID1");
        cm.setType("T1");
        cm.setPreferred(Boolean.TRUE);
        cm.setMediumType("M1");
        cm.setPhoneNumber("123");
        cm.setEmailAddress("a@b.c");

        ValidFor vf = mock(ValidFor.class);
        MediumCharacteristic mc = mock(MediumCharacteristic.class);

        cm.setValidFor(vf);
        cm.setCity("CityX");
        cm.setPostCode("ZIP");
        cm.setStreet1("Street 1");
        cm.setMediumCharacteristic(mc);

        assertEquals("ID1", cm.getId());
        assertEquals("T1", cm.getType());
        assertTrue(cm.getPreferred());
        assertEquals("M1", cm.getMediumType());
        assertEquals("123", cm.getPhoneNumber());
        assertEquals("a@b.c", cm.getEmailAddress());
        assertSame(vf, cm.getValidFor());
        assertEquals("CityX", cm.getCity());
        assertEquals("ZIP", cm.getPostCode());
        assertEquals("Street 1", cm.getStreet1());
        assertSame(mc, cm.getMediumCharacteristic());
    }

    @Test
    void jsonSerializationRespectsAtType() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ContactMedium cm = new ContactMedium();
        cm.setId("ID2");
        cm.setType("CustomType");
        cm.setPreferred(false);
        cm.setMediumType("MT");
        cm.setPhoneNumber("321");
        cm.setEmailAddress("x@y.z");
        cm.setCity("C");
        cm.setPostCode("P");
        cm.setStreet1("S1");

        String json = mapper.writeValueAsString(cm);
        assertTrue(json.contains("\"@type\":\"CustomType\""));
        assertTrue(json.contains("\"id\":\"ID2\""));

        ContactMedium fromJson = mapper.readValue(json, ContactMedium.class);
        assertEquals("CustomType", fromJson.getType());
        assertEquals("ID2", fromJson.getId());
        assertEquals("321", fromJson.getPhoneNumber());
        assertEquals("x@y.z", fromJson.getEmailAddress());
    }
}
