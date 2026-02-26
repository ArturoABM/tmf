package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserSCIM2Test {

    @Test
    void defaultConstructor_AllFieldsNull() {
        UserSCIM2 user = new UserSCIM2();
        assertNull(user.getUserId(),       "userId should start null");
        assertNull(user.getUserName(),     "userName should start null");
        assertNull(user.getFirstName(),    "firstName should start null");
        assertNull(user.getLastName(),     "lastName should start null");
        assertNull(user.getEmail(),        "email should start null");
        assertNull(user.getPhone(),        "phone should start null");
        assertNull(user.getConsent(),      "consent should start null");
        assertNull(user.getUrlPhoto(),     "urlPhoto should start null");
        assertNull(user.getNumberConsents(),"numberConsents should start null");
        assertNull(user.getIsAdmin(),      "isAdmin should start null");
    }

    @Test
    void gettersAndSetters_WorkAsExpected() {
        UserSCIM2 user = new UserSCIM2();
        user.setUserId("U123");
        user.setUserName("jdoe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john.doe@example.com");
        user.setPhone("555-1234");
        user.setConsent("Y");
        user.setUrlPhoto("http://img");
        user.setNumberConsents("2");
        user.setIsAdmin("true");

        assertEquals("U123", user.getUserId());
        assertEquals("jdoe", user.getUserName());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("john.doe@example.com", user.getEmail());
        assertEquals("555-1234", user.getPhone());
        assertEquals("Y", user.getConsent());
        assertEquals("http://img", user.getUrlPhoto());
        assertEquals("2", user.getNumberConsents());
        assertEquals("true", user.getIsAdmin());
    }

    @Test
    void equals_hashCode_and_toString_Consistent() {
        UserSCIM2 a = new UserSCIM2();
        a.setUserId("X");
        a.setEmail("e@x.com");

        UserSCIM2 b = new UserSCIM2();
        b.setUserId("X");
        b.setEmail("e@x.com");

        // reflexive, symmetric
        assertEquals(a, b);
        assertEquals(b, a);
        // hashCode consistent with equals
        assertEquals(a.hashCode(), b.hashCode());
        // toString includes key fields
        String ts = a.toString();
        assertTrue(ts.contains("userId=X"));
        assertTrue(ts.contains("email=e@x.com"));
    }
}
