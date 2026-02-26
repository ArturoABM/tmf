package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndividualNewDomainTest {

    private IndividualNewDomain dom;

    @BeforeEach
    void setup() {
        dom = new IndividualNewDomain();
    }

    @Test
    void defaultValuesAreNull() {
        assertNull(dom.getId());
        assertNull(dom.getType());
        assertNull(dom.getBaseType());
        assertNull(dom.getSchemaLocation());
        assertNull(dom.getHref());
        assertNull(dom.getName());
        assertNull(dom.getStatus());
        assertNull(dom.getBirthDate());
        assertNull(dom.getGivenName());
        assertNull(dom.getPreferredGivenName());
        assertNull(dom.getFamilyName());
        assertNull(dom.getFullName());
        assertNull(dom.getGender());
        assertNull(dom.getPartyCharacteristic());
        assertNull(dom.getContactMedium());
    }

    @Test
    void settersAndGettersWork() {
        List<AbstractCharacteristicDomain> listChar = List.of(mock(AbstractCharacteristicDomain.class));
        List<ContactMediumDomain> listContact = List.of(mock(ContactMediumDomain.class));

        dom.setId("ID");
        dom.setType("TypeVal");
        dom.setBaseType("Base");
        dom.setSchemaLocation("SchemaLoc");
        dom.setHref("/href");
        dom.setName("NameVal");
        dom.setStatus("Stat");
        dom.setBirthDate("2000-01-01");
        dom.setGivenName("Giv");
        dom.setPreferredGivenName("Pref");
        dom.setFamilyName("Fam");
        dom.setFullName("Giv Fam");
        dom.setGender("M");
        dom.setPartyCharacteristic(listChar);
        dom.setContactMedium(listContact);

        assertEquals("ID", dom.getId());
        assertEquals("TypeVal", dom.getType());
        assertEquals("Base", dom.getBaseType());
        assertEquals("SchemaLoc", dom.getSchemaLocation());
        assertEquals("/href", dom.getHref());
        assertEquals("NameVal", dom.getName());
        assertEquals("Stat", dom.getStatus());
        assertEquals("2000-01-01", dom.getBirthDate());
        assertEquals("Giv", dom.getGivenName());
        assertEquals("Pref", dom.getPreferredGivenName());
        assertEquals("Fam", dom.getFamilyName());
        assertEquals("Giv Fam", dom.getFullName());
        assertEquals("M", dom.getGender());
        assertSame(listChar, dom.getPartyCharacteristic());
        assertSame(listContact, dom.getContactMedium());
    }

    @Test
    void jsonSerializationRespectsJsonPropertyNames() throws Exception {
        dom.setId("ID2");
        dom.setType("T2");
        dom.setBaseType("B2");
        dom.setSchemaLocation("S2");
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(dom);
        assertTrue(json.contains("\"@type\":\"T2\""));
        assertTrue(json.contains("\"@baseType\":\"B2\""));
        assertTrue(json.contains("\"@schemaLocation\":\"S2\""));
        assertTrue(json.contains("\"id\":\"ID2\""));
    }

    @Test
    void jsonRoundTripPreservesAllFields() throws Exception {
        dom.setId("ID3");
        dom.setType("T3");
        dom.setBaseType("B3");
        dom.setSchemaLocation("S3");
        dom.setHref("H3");
        dom.setName("N3");
        dom.setStatus("ST3");
        dom.setBirthDate("BD3");
        dom.setGivenName("G3");
        dom.setPreferredGivenName("P3");
        dom.setFamilyName("F3");
        dom.setFullName("G3 F3");
        dom.setGender("X");
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(dom);
        IndividualNewDomain from = mapper.readValue(json, IndividualNewDomain.class);

        assertEquals(dom.getId(), from.getId());
        assertEquals(dom.getType(), from.getType());
        assertEquals(dom.getBaseType(), from.getBaseType());
        assertEquals(dom.getSchemaLocation(), from.getSchemaLocation());
        assertEquals(dom.getHref(), from.getHref());
        assertEquals(dom.getName(), from.getName());
        assertEquals(dom.getStatus(), from.getStatus());
        assertEquals(dom.getBirthDate(), from.getBirthDate());
        assertEquals(dom.getGivenName(), from.getGivenName());
        assertEquals(dom.getPreferredGivenName(), from.getPreferredGivenName());
        assertEquals(dom.getFamilyName(), from.getFamilyName());
        assertEquals(dom.getFullName(), from.getFullName());
        assertEquals(dom.getGender(), from.getGender());
    }
}
