package mx.att.digital.api.tmf632.models.util;

import mx.att.digital.api.tmf632.models.*;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IndividualUtilTest {

    private final IndividualUtil util = new IndividualUtil();

    @Test
    void buildIndividualDomain_nullConnectorNullPhoto_emptyListsAndDefaultsSet() {
        // arrange
        UserSCIM2 scim = mock(UserSCIM2.class);
        when(scim.getUserId()).thenReturn("U1");
        when(scim.getFirstName()).thenReturn("Alice");
        when(scim.getLastName()).thenReturn("Smith");
        when(scim.getUrlPhoto()).thenReturn(null);

        // act
        IndividualNewDomain ind = util.buildIndividualDomain(scim, null);

        // assert core fields
        assertEquals("/partyManagement/v5/individual/U1", ind.getHref());
        assertEquals("https://schemas.company.com/tmf632/Individual", ind.getSchemaLocation());
        assertEquals("Individual", ind.getType());
        assertEquals("Party", ind.getBaseType());
        assertEquals("U1", ind.getId());
        assertEquals("Alice", ind.getGivenName());
        assertEquals("Alice Smith", ind.getFullName());
        assertEquals("ciam.user.profileName", ind.getPreferredGivenName());
        assertEquals("ciam.accountStatus", ind.getStatus());
        assertEquals("user-connector.user.profile.birthDay", ind.getBirthDate());

        // lists empty
        assertTrue(ind.getContactMedium().isEmpty());
        assertTrue(ind.getPartyCharacteristic().isEmpty());
    }

}
