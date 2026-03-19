package mx.att.digital.api.tmf632.application.usecase.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.util.List;

import mx.att.digital.api.tmf632.infrastructure.in.rest.request.*;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorAddress;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorConsent;

/**
 * Unit tests for {@link UserConnectorUtil}.
 */
@ExtendWith(MockitoExtension.class)
class UserConnectorUtilTest {

    @Test
    void getAddressUser_whenContactMediumIsNull_thenReturnsEmptyList() {
        var request = mock(IndividualTMF632.class);
        when(request.getContactMedium()).thenReturn(null);

        var result = UserConnectorUtil.getAddressUser(request);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAddressUser_withGeographicAddress_shouldMapAllFields() {
        var request = mock(IndividualTMF632.class);
        var cm = mock(ContactMedium.class);
        var mc = mock(MediumCharacteristic.class);

        when(cm.getType()).thenReturn("GeographicAddressContactMedium");
        when(cm.getId()).thenReturn("addr-123");
        when(cm.getPostCode()).thenReturn("99999");
        when(cm.getCity()).thenReturn("EstadoX");
        when(cm.getStreet1()).thenReturn("Calle Falsa 123");
        when(cm.getMediumCharacteristic()).thenReturn(mc);
        when(mc.getNeighborhood()).thenReturn("Colonia1");
        when(mc.getMunicipality()).thenReturn("Municipio1");
        when(mc.getReference()).thenReturn("Entre A y B");

        when(request.getContactMedium()).thenReturn(List.of(cm));

        var list = UserConnectorUtil.getAddressUser(request);
        assertEquals(1, list.size());

        UserConnectorAddress addr = list.get(0);
        assertEquals("addr-123",         addr.getAddressId());
        assertEquals("99999",            addr.getPostalCode());
        assertEquals("Colonia1",         addr.getNeighborhood());
        assertEquals("EstadoX",          addr.getState());
        assertEquals("Municipio1",       addr.getMunicipality());
        assertEquals("Calle Falsa 123",  addr.getStreetAndNumber());
        assertEquals("Entre A y B",      addr.getReference());
        assertTrue(addr.getIsActive());
        assertNotNull(addr.getCreatedAt());
        assertNotNull(addr.getUpdatedAt());
    }

    @Test
    void getConsentsUser_shouldMapAllFields_withConsistentTimestamps() {
        var request    = mock(IndividualTMF632.class);
        var consentIn  = mock(Consent.class);

        when(consentIn.getConsentId()).thenReturn("C-001");
        when(consentIn.getConsentType()).thenReturn("TYPE_X");
        when(consentIn.getStatus()).thenReturn("GRANTED");

        try (MockedStatic<IndividualTMF632Util> utilities = mockStatic(IndividualTMF632Util.class)) {
            utilities.when(() -> IndividualTMF632Util.getConsentsFromRequest(request))
                    .thenReturn(List.of(consentIn));

            List<UserConnectorConsent> result = UserConnectorUtil.getConsentsUser(request);

            assertEquals(1, result.size());
            UserConnectorConsent uc = result.get(0);

            assertEquals("C-001",   uc.getConsentId());
            assertEquals("TYPE_X",  uc.getConsentType());
            assertEquals("GRANTED", uc.getStatus());
            // createdAt and updatedAt should be parsable OffsetDateTime strings
            OffsetDateTime.parse(uc.getCreatedAt());
            OffsetDateTime.parse(uc.getUpdatedAt());
        }
    }
}
