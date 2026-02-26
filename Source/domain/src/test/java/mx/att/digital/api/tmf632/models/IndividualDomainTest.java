package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndividualDomainTest {

    @Test
    void defaultConstructor_fieldsAreNull() {
        IndividualDomain dom = new IndividualDomain();
        assertNull(dom.getId());
        assertNull(dom.getName());
        assertNull(dom.getGender());
        assertNull(dom.getPlaceOfBirth());
        assertNull(dom.getCountryOfBirth());
        assertNull(dom.getNationality());
        assertNull(dom.getMaritalStatus());
        assertNull(dom.getStatus());
    }

    @Test
    void jsonIgnoreUnknownProperties_deserializationSucceeds() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = "{"
            + "\"id\":\"J1\","
            + "\"name\":\"Jake\","
            + "\"gender\":\"NB\","
            + "\"placeOfBirth\":\"X\","
            + "\"countryOfBirth\":\"Y\","
            + "\"nationality\":\"Z\","
            + "\"maritalStatus\":\"Single\","
            + "\"status\":null,"
            + "\"extraField\":\"ignored\""
            + "}";

        IndividualDomain dom = mapper.readValue(json, IndividualDomain.class);
        assertEquals("J1", dom.getId());
        assertEquals("Jake", dom.getName());
        assertEquals("NB", dom.getGender());
        assertEquals("X", dom.getPlaceOfBirth());
        assertEquals("Y", dom.getCountryOfBirth());
        assertEquals("Z", dom.getNationality());
        assertEquals("Single", dom.getMaritalStatus());
        assertNull(dom.getStatus());
    }
}
