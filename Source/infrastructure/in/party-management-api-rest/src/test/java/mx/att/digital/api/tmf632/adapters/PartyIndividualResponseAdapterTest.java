package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PartyIndividualResponseAdapterTest {

    private PartyIndividualResponseAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PartyIndividualResponseAdapter();
    }

    @Test
    void toIndividualDto_emptyConnectorProducesNoCharacteristicsOrContacts() {
        UserCIM2 scim = mock(UserCIM2.class);
        when(scim.userId()).thenReturn("u1");
        when(scim.isAdmin()).thenReturn("false");

        UserConnector connector = mock(UserConnector.class);
        when(connector.interestedTAGs()).thenReturn(null);
        when(connector.consents()).thenReturn(null);
        when(connector.contacts()).thenReturn(null);
        when(connector.msisdn()).thenReturn("");
        when(connector.email()).thenReturn("");
        when(connector.addresses()).thenReturn(null);

        IndividualNew dto = adapter.toIndividualDto(scim, connector);

        assertEquals("u1", dto.getId());
        assertEquals("/partyManagement/v5/individual/u1", dto.getHref());
        assertEquals("Individual", dto.getType());
        assertEquals("Party", dto.getBaseType());
        assertEquals("https://schemas.company.com/tmf632/Individual", dto.getSchemaLocation());
        assertTrue(dto.getPartyCharacteristic().isEmpty());
        assertTrue(dto.getContactMedium().isEmpty());
    }

    @Test
    void toIndividualDto_withInterestedTagsOnly() {
        UserCIM2 scim = mock(UserCIM2.class);
        when(scim.userId()).thenReturn("u2");
        when(scim.isAdmin()).thenReturn("true");

        UserConnector connector = mock(UserConnector.class);
        when(connector.interestedTAGs()).thenReturn(List.of("tagA", "tagB"));
        when(connector.consents()).thenReturn(null);
        when(connector.contacts()).thenReturn(null);
        when(connector.msisdn()).thenReturn("");
        when(connector.email()).thenReturn("");
        when(connector.addresses()).thenReturn(null);

        IndividualNew dto = adapter.toIndividualDto(scim, connector);

        assertEquals(1, dto.getPartyCharacteristic().size());
        PartyCharacteristic pc = dto.getPartyCharacteristic().get(0);
        assertEquals("StringArrayCharacteristic", pc.getType());
        assertEquals("array", pc.getValueType());
        assertEquals("interestingItem", pc.getName());
        assertEquals(List.of("tagA", "tagB"), pc.getValue());
    }

    @Test
    void toIndividualDto_withConsentsOnly() {
        UserCIM2 scim = mock(UserCIM2.class);
        when(scim.userId()).thenReturn("u3");
        when(scim.isAdmin()).thenReturn("false");

        ConsentUserConnector cu = mock(ConsentUserConnector.class);
        when(cu.consentId()).thenReturn("cid");
        when(cu.consentType()).thenReturn("ctype");
        when(cu.status()).thenReturn("s");
        when(cu.createdAt()).thenReturn("cAt");
        when(cu.updatedAt()).thenReturn("uAt");

        UserConnector connector = mock(UserConnector.class);
        when(connector.interestedTAGs()).thenReturn(null);
        when(connector.consents()).thenReturn(List.of(cu));
        when(connector.contacts()).thenReturn(null);
        when(connector.msisdn()).thenReturn("");
        when(connector.email()).thenReturn("");
        when(connector.addresses()).thenReturn(null);

        IndividualNew dto = adapter.toIndividualDto(scim, connector);

        assertEquals(1, dto.getPartyCharacteristic().size());
        PartyCharacteristic pc = dto.getPartyCharacteristic().get(0);
        assertEquals("consents", pc.getName());
        @SuppressWarnings("unchecked")
        List<Consent> list = (List<Consent>) pc.getValue();
        Consent c = list.get(0);
        assertEquals("cid", c.getConsentId());
        assertEquals("ctype", c.getConsentType());
        assertEquals("s", c.getStatus());
        assertEquals("cAt", c.getCreatedAt());
        assertEquals("uAt", c.getUpdatedAt());
    }

    @Test
    void toIndividualDto_withContactsOnly() {
        UserCIM2 scim = mock(UserCIM2.class);
        when(scim.userId()).thenReturn("u4");
        when(scim.isAdmin()).thenReturn("true");

        ContactUserConnector ct = mock(ContactUserConnector.class);
        when(ct.alias()).thenReturn("ali");
        when(ct.contactId()).thenReturn("cid2");
        when(ct.contactPhone()).thenReturn("555");
        when(ct.createdAt()).thenReturn("c2");
        when(ct.isActive()).thenReturn(true);
        when(ct.updatedAt()).thenReturn("u2");

        UserConnector connector = mock(UserConnector.class);
        when(connector.interestedTAGs()).thenReturn(null);
        when(connector.consents()).thenReturn(null);
        when(connector.contacts()).thenReturn(List.of(ct));
        when(connector.msisdn()).thenReturn("");
        when(connector.email()).thenReturn("");
        when(connector.addresses()).thenReturn(null);

        IndividualNew dto = adapter.toIndividualDto(scim, connector);

        assertEquals(1, dto.getPartyCharacteristic().size());
        PartyCharacteristic pc = dto.getPartyCharacteristic().get(0);
        assertEquals("contacts", pc.getName());
        @SuppressWarnings("unchecked")
        List<Contact> list = (List<Contact>) pc.getValue();
        Contact c = list.get(0);
        assertEquals("ali", c.getAlias());
        assertEquals("cid2", c.getContactId());
        assertEquals("555", c.getContactPhone());
        assertTrue(c.getIsActive());
    }

    @Test
    void buildListContactMedium_allTypes() {
        UserConnector connector = mock(UserConnector.class);
        when(connector.msisdn()).thenReturn("1234");
        when(connector.email()).thenReturn("a@b.com");

        AddressUserConnector addr = mock(AddressUserConnector.class);
        when(addr.addressId()).thenReturn("addr1");
        when(addr.createdAt()).thenReturn("dt");
        when(addr.state()).thenReturn("st");
        when(addr.postalCode()).thenReturn("pc");
        when(addr.streetAndNumber()).thenReturn("st1");
        when(addr.neighborhood()).thenReturn("nh");
        when(addr.municipality()).thenReturn("mun");
        when(addr.reference()).thenReturn("ref");
        when(connector.addresses()).thenReturn(List.of(addr));

        List<ContactMedium> list = adapter.buildListContactMedium(connector);
        assertEquals(3, list.size());

        ContactMedium phone = list.get(0);
        assertEquals("PhoneContactMedium", phone.getType());
        assertEquals("registerPhone", phone.getMediumType());
        assertEquals("1234", phone.getPhoneNumber());

        ContactMedium email = list.get(1);
        assertEquals("EmailContactMedium", email.getType());
        assertEquals("registerEmail", email.getMediumType());
        assertEquals("a@b.com", email.getPhoneNumber());

        ContactMedium geo = list.get(2);
        assertEquals("GeographicAddressContactMedium", geo.getType());
        assertEquals("addr1", geo.getId());
        assertEquals("dt", geo.getValidFor().getEndtDateTime());
        assertEquals("st", geo.getCity());
        assertEquals("pc", geo.getPostCode());
        assertEquals("st1", geo.getStreet1());
        MediumCharacteristic mc = geo.getMediumCharacteristic();
        assertEquals("GeographicAddressMX", mc.getType());
        assertEquals("nh", mc.getNeighborhood());
        assertEquals("mun", mc.getMunicipality());
        assertEquals("ref", mc.getReference());
    }

    @Test
    void toIndividualDto_userDeleteProducesInactive() {
        UserDeleteCIM2 del = mock(UserDeleteCIM2.class);
        when(del.userId()).thenReturn("del1");

        IndividualNew dto = adapter.toIndividualDto(del);
        assertEquals("del1", dto.getId());
        assertEquals("inacive", dto.getStatus());
    }
}
