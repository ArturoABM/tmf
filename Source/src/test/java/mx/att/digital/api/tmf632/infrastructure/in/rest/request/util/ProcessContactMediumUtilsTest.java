package mx.att.digital.api.tmf632.infrastructure.in.rest.request.util;

import mx.att.digital.api.tmf632.infrastructure.in.rest.request.ContactMedium;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.ContactMediumProcessResult;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.IndividualTMF632;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.MediumCharacteristic;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.ValidFor;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnector;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorAddress;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProcessContactMediumUtilsTest {

    private ProcessContactMediumUtils utils;
    private IndividualTMF632 request;
    private UserConnector userConnector;

    @BeforeEach
    void init() {
        utils = new ProcessContactMediumUtils();
        request = new IndividualTMF632();
        userConnector = new UserConnector();
    }

    @Test
    void processContactMedium_whenContactMediumIsNull() {
        request.setContactMedium(null);

        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        assertTrue(result.lstRequestUserAddress().isEmpty());
        assertTrue(result.lstAllAddress().isEmpty());
        assertTrue(result.lstIdsForRemove().isEmpty());
    }

    @Test
    void processContactMedium_whenContactMediumIsEmpty() {
        request.setContactMedium(List.of());

        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        assertTrue(result.lstRequestUserAddress().isEmpty());
        assertTrue(result.lstAllAddress().isEmpty());
        assertTrue(result.lstIdsForRemove().isEmpty());
    }

    @Test
    void processContactMedium_mapsPhoneAndEmail_only() {
        ContactMedium phone = new ContactMedium();
        phone.setType("PhoneContactMedium");
        phone.setPhoneNumber("555-0001");
        ContactMedium email = new ContactMedium();
        email.setType("EmailContactMedium");
        email.setEmailAddress("a@b.com");

        request.setContactMedium(List.of(phone, email));
        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        // no addresses or removals
        assertTrue(result.lstAllAddress().isEmpty());
        assertTrue(result.lstRequestUserAddress().isEmpty());
        assertTrue(result.lstIdsForRemove().isEmpty());

        assertEquals("555-0001", userConnector.getMsisdn());
        assertEquals("a@b.com", userConnector.getEmail());
    }

    @Test
    void processContactMedium_collectsAddressRemoval_onlyWhenEndDateTimePresent() {
        ContactMedium cm = new ContactMedium();
        cm.setId("ID123");
        ValidFor vf = new ValidFor();
        vf.setEndDateTime("2023-12-31T23:59:59Z");
        cm.setValidFor(vf);
        request.setContactMedium(List.of(cm));

        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        assertEquals(1, result.lstIdsForRemove().size());
        Map<String, String> map = result.lstIdsForRemove().get(0);
        assertEquals("ID123", map.get("addresses"));

        // no phone/email/geographic
        assertTrue(result.lstAllAddress().isEmpty());
        assertTrue(result.lstRequestUserAddress().isEmpty());
    }

    @Test
    void processContactMedium_collectsGeographicAddress_withoutCharacteristics() {
        ContactMedium geo = new ContactMedium();
        geo.setType("GeographicAddressContactMedium");
        geo.setId("G1");
        geo.setCity("CityX");
        geo.setPostCode("12345");
        geo.setStreet1("Main St");
        // no mediumCharacteristic
        request.setContactMedium(List.of(geo));

        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        // removal list empty
        assertTrue(result.lstIdsForRemove().isEmpty());

        // one address
        List<UserConnectorAddress> all = result.lstAllAddress();
        assertEquals(1, all.size());
        UserConnectorAddress address = all.get(0);
        assertEquals("G1", address.getAddressId());
        assertEquals("CityX", address.getState());
        assertEquals("12345", address.getPostalCode());
        assertEquals("Main St", address.getStreetAndNumber());
        assertNull(address.getNeighborhood());
        assertNull(address.getMunicipality());
        assertNull(address.getReference());

        // one request wrapping it
        List<UserConnectorRequest> reqs = result.lstRequestUserAddress();
        assertEquals(1, reqs.size());
        assertEquals(address, reqs.get(0).getUser().getAddresses().get(0));
    }

    @Test
    void processContactMedium_collectsGeographicAddress_withCharacteristics() {
        ContactMedium geo = new ContactMedium();
        geo.setType("GeographicAddressContactMedium");
        geo.setId("G2");
        geo.setCity("CityY");
        geo.setPostCode("54321");
        geo.setStreet1("2nd Ave");
        MediumCharacteristic mc = new MediumCharacteristic();
        mc.setNeighborhood("Nhood");
        mc.setMunicipality("Mun");
        mc.setReference("RefX");
        geo.setMediumCharacteristic(mc);

        request.setContactMedium(List.of(geo));
        ContactMediumProcessResult result =
            utils.processContactMedium(request, userConnector);

        UserConnectorAddress addr = result.lstAllAddress().get(0);
        assertEquals("Nhood", addr.getNeighborhood());
        assertEquals("Mun", addr.getMunicipality());
        assertEquals("RefX", addr.getReference());
    }
}
