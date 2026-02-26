package mx.att.digital.api.tmf632.models.util;

import mx.att.digital.api.tmf632.models.*;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndividualUtilTest {

    private final IndividualUtil util = new IndividualUtil();

    @Test
    void buildIndividualDomain_nullConnectorNullPhoto_emptyListsAndDefaultsSet() {
        // arrange
        UserSCIM2 scim = mock(UserSCIM2.class);
        @SuppressWarnings("static-access")
        UserConnector userConn = new UserConnectorMock().getUserById().user();
        when(scim.getUserId()).thenReturn("U1");
        when(scim.getFirstName()).thenReturn("Alice");
        when(scim.getLastName()).thenReturn("Smith");
        when(scim.getUrlPhoto()).thenReturn(null);

        // act
        IndividualNewDomain ind = util.buildIndividualDomain(scim, userConn);

        // assert core fields
        assertEquals("/partyManagement/v5/individual/U1", ind.getHref());
        assertEquals("https://schemas.company.com/tmf632/Individual", ind.getSchemaLocation());
        assertEquals("Individual", ind.getType());
        assertEquals("Party", ind.getBaseType());
        assertEquals("U1", ind.getId());
        assertEquals("Alice", ind.getGivenName());
        assertEquals("Alice Smith", ind.getFullName());
        assertEquals("PreferedName", ind.getPreferredGivenName());
        assertEquals("active", ind.getStatus());

        // lists empty
        assertFalse(ind.getContactMedium().isEmpty());
        assertFalse(ind.getPartyCharacteristic().isEmpty());
    }

}
