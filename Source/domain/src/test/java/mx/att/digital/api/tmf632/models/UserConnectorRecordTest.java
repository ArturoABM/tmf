package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserConnectorRecordTest {

    @Test
    void userConnectorObj_getterEqualsHashCodeToString() {
        UserConnectorRecord.UserConnector inner = new UserConnectorRecord.UserConnector(
                "U1", "555", "a@b.com", true,
                List.of("tagA", "tagB"), false, true,
                "2023-01-01T00:00:00Z", "2023-01-02T00:00:00Z",
                List.of(new UserConnectorRecord.AddressUserConnector(
                        "A1", "1000", "N", "S", "M", "St 1", "Ref", true,
                        "2023-01-05T00:00:00Z", "2023-01-06T00:00:00Z"
                )),
                List.of(new UserConnectorRecord.ConsentUserConnector(
                        "C1", "type1", "OK",
                        "2023-02-01T00:00:00Z", "2023-02-02T00:00:00Z"
                )),
                List.of(new UserConnectorRecord.ContactUserConnector(
                        "CT1", "alias", "1234", false,
                        "2023-03-01T00:00:00Z", "2023-03-02T00:00:00Z"
                ))
        );
        UserConnectorRecord.UserConnectorObj obj1 = new UserConnectorRecord.UserConnectorObj(inner);
        UserConnectorRecord.UserConnectorObj obj2 = new UserConnectorRecord.UserConnectorObj(inner);

        // getter
        assertSame(inner, obj1.user());
        // equals & hashCode
        assertEquals(obj1, obj2);
        assertEquals(obj1.hashCode(), obj2.hashCode());
        // toString contains component text
        String ts = obj1.toString();
        assertTrue(ts.contains("U1"));
        assertTrue(ts.contains("a@b.com"));
    }

    @Test
    void userConnectorResponse_gettersEqualsHashCodeToString() {
        UserConnectorRecord.UserConnectorResponse r1 =
                new UserConnectorRecord.UserConnectorResponse("200", "OK", "Cust1");
        UserConnectorRecord.UserConnectorResponse r2 =
                new UserConnectorRecord.UserConnectorResponse("200", "OK", "Cust1");

        assertEquals("200", r1.code());
        assertEquals("OK", r1.message());
        assertEquals("Cust1", r1.customerId());
        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
        assertTrue(r1.toString().contains("OK"));
    }

    @Test
    void userConnector_gettersEqualsHashCodeToString() {
        List<String> tags = List.of("t1");
        UserConnectorRecord.UserConnector u1 = new UserConnectorRecord.UserConnector(
                "U2", "777", "x@y.z", false,
                tags, true, false,
                "C1", "U1",
                null, null, null
        );
        UserConnectorRecord.UserConnector u2 = new UserConnectorRecord.UserConnector(
                "U2", "777", "x@y.z", false,
                tags, true, false,
                "C1", "U1",
                null, null, null
        );

        assertEquals("U2", u1.userId());
        assertEquals("777", u1.msisdn());
        assertEquals("x@y.z", u1.email());
        assertFalse(u1.isPasswordTMP());
        assertSame(tags, u1.interestedTAGs());
        assertTrue(u1.verifiedEmail());
        assertFalse(u1.isActive());
        assertEquals("C1", u1.createdAt());
        assertEquals("U1", u1.updatedAt());
        assertNull(u1.addresses());
        assertNull(u1.consents());
        assertNull(u1.contacts());
        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
        assertTrue(u1.toString().contains("U2"));
    }

    @Test
    void addressUserConnector_gettersEqualsHashCodeToString() {
        UserConnectorRecord.AddressUserConnector a1 =
                new UserConnectorRecord.AddressUserConnector(
                        "A2", "2000", "NB", "ST", "MUN", "Street", "RefX",
                        false, "2023-04-01T00:00:00Z", "2023-04-02T00:00:00Z"
                );
        UserConnectorRecord.AddressUserConnector a2 =
                new UserConnectorRecord.AddressUserConnector(
                        "A2", "2000", "NB", "ST", "MUN", "Street", "RefX",
                        false, "2023-04-01T00:00:00Z", "2023-04-02T00:00:00Z"
                );

        assertEquals("A2", a1.addressId());
        assertEquals("2000", a1.postalCode());
        assertEquals("NB", a1.neighborhood());
        assertEquals("ST", a1.state());
        assertEquals("MUN", a1.municipality());
        assertEquals("Street", a1.streetAndNumber());
        assertEquals("RefX", a1.reference());
        assertFalse(a1.isActive());
        assertEquals("2023-04-01T00:00:00Z", a1.createdAt());
        assertEquals("2023-04-02T00:00:00Z", a1.updatedAt());
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertTrue(a1.toString().contains("A2"));
    }

    @Test
    void consentUserConnector_gettersEqualsHashCodeToString() {
        UserConnectorRecord.ConsentUserConnector c1 =
                new UserConnectorRecord.ConsentUserConnector(
                        "C2", "type2", "STAT", "2023-05-01T00:00:00Z", "2023-05-02T00:00:00Z"
                );
        UserConnectorRecord.ConsentUserConnector c2 =
                new UserConnectorRecord.ConsentUserConnector(
                        "C2", "type2", "STAT", "2023-05-01T00:00:00Z", "2023-05-02T00:00:00Z"
                );

        assertEquals("C2", c1.consentId());
        assertEquals("type2", c1.consentType());
        assertEquals("STAT", c1.status());
        assertEquals("2023-05-01T00:00:00Z", c1.createdAt());
        assertEquals("2023-05-02T00:00:00Z", c1.updatedAt());
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertTrue(c1.toString().contains("type2"));
    }

    @Test
    void contactUserConnector_gettersEqualsHashCodeToString() {
        UserConnectorRecord.ContactUserConnector ct1 =
                new UserConnectorRecord.ContactUserConnector(
                        "CT2", "ali", "9999", true,
                        "2023-06-01T00:00:00Z", "2023-06-02T00:00:00Z"
                );
        UserConnectorRecord.ContactUserConnector ct2 =
                new UserConnectorRecord.ContactUserConnector(
                        "CT2", "ali", "9999", true,
                        "2023-06-01T00:00:00Z", "2023-06-02T00:00:00Z"
                );

        assertEquals("CT2", ct1.contactId());
        assertEquals("ali", ct1.alias());
        assertEquals("9999", ct1.contactPhone());
        assertTrue(ct1.isActive());
        assertEquals("2023-06-01T00:00:00Z", ct1.createdAt());
        assertEquals("2023-06-02T00:00:00Z", ct1.updatedAt());
        assertEquals(ct1, ct2);
        assertEquals(ct1.hashCode(), ct2.hashCode());
        assertTrue(ct1.toString().contains("ali"));
    }
}
