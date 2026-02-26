package mx.att.digital.api.tmf632.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;

class UserConnectorMockTest {

    @Test
    void testGetUserByIdResponse() {
        UserConnectorGetResponse response = UserConnectorMock.getUserById();
        assertNotNull(response, "Response should not be null");

        UserConnector user = response.user();
        assertNotNull(user, "UserConnector should not be null");

        // Verify basic fields
        assertEquals("0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8", user.userId());
        assertEquals("5530305696", user.msisdn());
        assertEquals("mb837p@hotmail.com", user.email());
        assertTrue(user.isActive());


        // Verify interested tags
        List<String> tags = user.interestedTAGs();
        assertEquals(3, tags.size());
        assertTrue(tags.contains("Celulares"));
        assertTrue(tags.contains("Viajes"));

        // Verify contacts
        List<ContactUserConnector> contacts = user.contacts();
        assertEquals(2, contacts.size());
        ContactUserConnector c1 = contacts.get(0);
        assertEquals("1", c1.contactId());
        assertEquals("Val Yañez", c1.alias());
        assertTrue(c1.isActive());

        // Verify consents
        List<ConsentUserConnector> consents = user.consents();
        assertEquals(2, consents.size());
        ConsentUserConnector s1 = consents.get(0);
        assertEquals("Login app", s1.consentId());
        assertEquals("granted", s1.status());

        // Verify addresses
        List<AddressUserConnector> addresses = user.addresses();
        assertEquals(2, addresses.size());
        AddressUserConnector a1 = addresses.get(0);
        assertEquals("Casa principal", a1.addressId());
        assertTrue(a1.isActive());

        // Verify creation/update timestamps
        assertEquals("2022-12-06T14:52:00Z", user.createdAt());
        assertEquals("2022-12-06T14:52:00Z", user.updatedAt());
    }

    @Test
    void testDeleteUserResponse() {
        UserConnectorDeleteResponse response = UserConnectorMock.deleteUser();
        assertNotNull(response, "Response should not be null");

        UserConnectorDelete deleted = response.user();
        assertNotNull(deleted, "UserConnectorDelete should not be null");

        // Verify fields on delete
        assertEquals("00", deleted.code());
        assertEquals("User deleted successfully", deleted.message());
        assertEquals("0bf1cbc9-0e00-455e-8a48-6f6c6e8bf0d8", deleted.customerId());
    }
}
