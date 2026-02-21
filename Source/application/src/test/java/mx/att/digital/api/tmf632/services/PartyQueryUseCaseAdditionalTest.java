package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDelete;
import mx.att.digital.api.tmf632.ports.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.ports.out.UserConnectorPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyQueryUseCaseTest {

    @Mock PostpaidConnectorPort postpaid;
    @Mock PrepaidConnectorPort prepaid;
    @Mock CustomSCIM2ConnectorPort customSCIM2;
    @Mock UserConnectorPort userConnector;

    @InjectMocks
    PartyQueryUseCase useCase;

    IndividualDomain indPost = mock(IndividualDomain.class);
    IndividualDomain indPre  = mock(IndividualDomain.class);
    OrganizationDomain orgPost = mock(OrganizationDomain.class);
    OrganizationDomain orgPre  = mock(OrganizationDomain.class);
    UserCIM2 userById = mock(UserCIM2.class);
    UserCIM2 userByName = mock(UserCIM2.class);
    UserDeleteCIM2 delUser = mock(UserDeleteCIM2.class);
    UserConnector uc = mock(UserConnector.class);
    UserConnectorDelete ucd = mock(UserConnectorDelete.class);

    @BeforeEach
    void setup() {
        // default stubbing
        when(postpaid.retrieveIndividual("1")).thenReturn(indPost);
        when(prepaid.retrieveIndividual("1")).thenReturn(indPre);
        when(postpaid.retrieveOrganization("1")).thenReturn(orgPost);
        when(prepaid.retrieveOrganization("1")).thenReturn(orgPre);
        when(postpaid.retrieveIndividualByCustomerdn("m1")).thenReturn(indPost);
        when(prepaid.retrieveIndividualByMdn("m1")).thenReturn(indPre);
        when(customSCIM2.retrieveUserInfoById("long-id-1234567890123456789012345678901")).thenReturn(userById);
        when(customSCIM2.retrieveUserInfoByName("short")).thenReturn(userByName);
        when(customSCIM2.deleteUserById("del-id")).thenReturn(delUser);
    }

    // retrieveIndividual
    @Test
    void retrieveIndividual_nullOrBlankId_returnsNull() {
        assertNull(useCase.retrieveIndividual(null, "POSTPAID"));
        assertNull(useCase.retrieveIndividual("   ", "PREPAID"));
    }
    @Test
    void retrieveIndividual_postpaidSegment() {
        assertSame(indPost, useCase.retrieveIndividual("1", " POSTPAID "));
        verify(postpaid).retrieveIndividual("1");
        verifyNoMoreInteractions(prepaid);
    }
    @Test
    void retrieveIndividual_prepaidSegment() {
        assertSame(indPre, useCase.retrieveIndividual("1", "PREPAID"));
        verify(prepaid).retrieveIndividual("1");
    }
    @Test
    void retrieveIndividual_defaultFallsBack() {
        // postpaid returns null → use prepaid
        when(postpaid.retrieveIndividual("2")).thenReturn(null);
        assertSame(indPre, useCase.retrieveIndividual("2", "foo"));
    }
    // retrieveOrganization
    @Test
    void retrieveOrganization_nullOrBlank_returnsNull() {
        assertNull(useCase.retrieveOrganization(null, "any"));
        assertNull(useCase.retrieveOrganization(" ", "POSTPAID"));
    }
    @Test
    void retrieveOrganization_postpaid() {
        assertSame(orgPost, useCase.retrieveOrganization("1", "POSTPAID"));
        verify(postpaid).retrieveOrganization("1");
    }
    @Test
    void retrieveOrganization_prepaid() {
        assertSame(orgPre, useCase.retrieveOrganization("1", "PREPAID"));
    }
    @Test
    void retrieveOrganization_defaultFallback() {
        when(postpaid.retrieveOrganization("2")).thenReturn(null);
        assertSame(orgPre, useCase.retrieveOrganization("2", "BOTH"));
    }

    // retrieveIndividualByMsisdn
    @Test
    void retrieveIndividualByMsisdn_nullOrBlank_returnsNull() {
        assertNull(useCase.retrieveIndividualByMsisdn(null, "X"));
        assertNull(useCase.retrieveIndividualByMsisdn(" ", "X"));
    }
    @Test
    void retrieveIndividualByMsisdn_postpaid() {
        assertSame(indPost, useCase.retrieveIndividualByMsisdn("m1", "POSTPAID"));
    }
    @Test
    void retrieveIndividualByMsisdn_prepaid() {
        assertSame(indPre, useCase.retrieveIndividualByMsisdn("m1", "PREPAID"));
    }
    @Test
    void retrieveIndividualByMsisdn_defaultFallback() {
        when(postpaid.retrieveIndividualByCustomerdn("m2")).thenReturn(null);
        assertSame(indPre, useCase.retrieveIndividualByMsisdn("m2", "unknown"));
    }

    // retrieveUserFromSCIM2
    @Test
    void retrieveUserFromSCIM2_nullOrBlank_returnsNull() {
        assertNull(useCase.retrieveUserFromSCIM2(null));
        assertNull(useCase.retrieveUserFromSCIM2(""));
    }
    @Test
    void retrieveUserFromSCIM2_byIdLength() {
        String longId = "long-id-1234567890123456789012345678901";
        assertSame(userById, useCase.retrieveUserFromSCIM2(longId));
    }
    @Test
    void retrieveUserFromSCIM2_byNameLength() {
        assertSame(userByName, useCase.retrieveUserFromSCIM2("short"));
    }

    // deleteUserFromSCIM2
    @Test
    void deleteUserFromSCIM2_nullOrBlank_returnsNull() {
        assertNull(useCase.deleteUserFromSCIM2(null));
        assertNull(useCase.deleteUserFromSCIM2("  "));
    }
    @Test
    void deleteUserFromSCIM2_validId() {
        assertSame(delUser, useCase.deleteUserFromSCIM2("del-id"));
    }

    // retrieveUserByIdFromConnector
    @Test
    void retrieveUserByIdFromConnector_nullOrBlank_returnsNull() {
        assertNull(useCase.retrieveUserByIdFromConnector(null));
        assertNull(useCase.retrieveUserByIdFromConnector(""));
    }
    @Test
    void retrieveUserByIdFromConnector_valid() {
        // when userConnector.retrieveUserById returns a wrapper for uc
        assertSame(uc, useCase.retrieveUserByIdFromConnector("u1"));
    }

    // deleteUserByIdFromConnector
    @Test
    void deleteUserByIdFromConnector_nullOrBlank_returnsNull() {
        assertNull(useCase.deleteUserByIdFromConnector(null));
        assertNull(useCase.deleteUserByIdFromConnector(""));
    }
    @Test
    void deleteUserByIdFromConnector_valid() {
        assertSame(ucd, useCase.deleteUserByIdFromConnector("u1"));
    }
}
