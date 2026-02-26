package mx.att.digital.api.tmf632.models.util;

import mx.att.digital.api.tmf632.models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelUtilTest {

    private ModelUtil util;
    private IndividualNewDomain ind;
    private UserSCIM2 user;

    @BeforeEach
    void setUp() {
        util = new ModelUtil();
        ind = mock(IndividualNewDomain.class);
        user = mock(UserSCIM2.class);
    }

    @Test
    void buildUserSCIM2_allNull_noInteractions() {
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getContactMedium()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        UserSCIM2 result = util.buildUserSCIM2(ind, user);

        verifyNoInteractions(user);
        assertSame(user, result);
    }

    @Test
    void buildUserSCIM2_onlyGiven_setsFirstName() {
        when(ind.getGivenName()).thenReturn("G");
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getContactMedium()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setFirstName("G");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_onlyFamily_setsLastName() {
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn("F");
        when(ind.getContactMedium()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setLastName("F");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_phoneContact_setsPhone() {
        ContactMediumDomain cm = mock(ContactMediumDomain.class);
        when(cm.getType()).thenReturn("PhoneContactMedium");
        when(cm.getPhoneNumber()).thenReturn("123");
        when(ind.getContactMedium()).thenReturn(List.of(cm));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setPhone("123");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_emailContact_setsEmail() {
        ContactMediumDomain cm = mock(ContactMediumDomain.class);
        when(cm.getType()).thenReturn("EmailContactMedium");
        when(cm.getEmailAddress()).thenReturn("e@d.com");
        when(ind.getContactMedium()).thenReturn(List.of(cm));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setEmail("e@d.com");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_bothContacts_setsPhoneAndEmail() {
        ContactMediumDomain p = mock(ContactMediumDomain.class);
        when(p.getType()).thenReturn("PhoneContactMedium");
        when(p.getPhoneNumber()).thenReturn("P");
        ContactMediumDomain e = mock(ContactMediumDomain.class);
        when(e.getType()).thenReturn("EmailContactMedium");
        when(e.getEmailAddress()).thenReturn("E");
        when(ind.getContactMedium()).thenReturn(List.of(p, e));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setPhone("P");
        verify(user).setEmail("E");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_noMatchingContacts_noContactSet() {
        ContactMediumDomain cm = mock(ContactMediumDomain.class);
        when(cm.getType()).thenReturn("Other");
        when(ind.getContactMedium()).thenReturn(List.of(cm));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getPartyCharacteristic()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verifyNoInteractions(user);
    }

    @Test
    void buildUserSCIM2_avatarPicture_setsUrlPhoto() {
        StringCharacteristicDomain ch = mock(StringCharacteristicDomain.class);
        when(ch.getName()).thenReturn("avatarPicture");
        when(ch.getValue()).thenReturn("URL");
        when(ind.getPartyCharacteristic()).thenReturn(List.of(ch));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getContactMedium()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verify(user).setUrlPhoto("URL");
        verifyNoMoreInteractions(user);
    }

    @Test
    void buildUserSCIM2_wrongNameOrType_noPhotoSet() {
        // name mismatch
        StringCharacteristicDomain c1 = mock(StringCharacteristicDomain.class);
        when(c1.getName()).thenReturn("other");
        // right name but wrong subtype
        AbstractCharacteristicDomain c2 = mock(AbstractCharacteristicDomain.class);
        when(c2.getName()).thenReturn("avatarPicture");

        when(ind.getPartyCharacteristic()).thenReturn(List.of(c1, c2));
        when(ind.getGivenName()).thenReturn(null);
        when(ind.getFamilyName()).thenReturn(null);
        when(ind.getContactMedium()).thenReturn(null);

        util.buildUserSCIM2(ind, user);

        verifyNoInteractions(user);
    }
}
