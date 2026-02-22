package mx.att.digital.api.tmf632.services;

import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.OrganizationDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord;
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

  @Mock private PostpaidConnectorPort postpaid;
  @Mock private PrepaidConnectorPort prepaid;
  @Mock private CustomSCIM2ConnectorPort customSCIM2;
  @Mock private UserConnectorPort userConnector;

  @InjectMocks
  private PartyQueryUseCase useCase;

  private final IndividualDomain indPost = mock(IndividualDomain.class);
  private final IndividualDomain indPre  = mock(IndividualDomain.class);
  private final OrganizationDomain orgPost = mock(OrganizationDomain.class);
  private final OrganizationDomain orgPre  = mock(OrganizationDomain.class);
  private final UserCIM2 userById   = mock(UserCIM2.class);
  private final UserCIM2 userByName = mock(UserCIM2.class);
  private final UserDeleteCIM2 delUser = mock(UserDeleteCIM2.class);
  private final UserConnector uc    = mock(UserConnector.class);
  private final UserConnectorDelete ucd = mock(UserConnectorDelete.class);

  @BeforeEach
  void setUp() {
    // retrieveIndividual stubs
    lenient().when(postpaid.retrieveIndividual("1")).thenReturn(indPost);
    lenient().when(prepaid.retrieveIndividual("1")).thenReturn(indPre);

    // retrieveOrganization stubs
    lenient().when(postpaid.retrieveOrganization("1")).thenReturn(orgPost);
    lenient().when(prepaid.retrieveOrganization("1")).thenReturn(orgPre);

    // retrieveIndividualByMsisdn stubs
    lenient(). when(postpaid.retrieveIndividualByCustomerdn("m1")).thenReturn(indPost);
    lenient().when(prepaid.retrieveIndividualByMdn("m1")).thenReturn(indPre);

    // SCIM2 stubs
    lenient().when(customSCIM2.retrieveUserInfoById("LONG_ID_EXCEEDING_30_CHARS_1234567890")).thenReturn(userById);
    lenient().when(customSCIM2.retrieveUserInfoByName("shortName")).thenReturn(userByName);
    lenient().when(customSCIM2.deleteUserById("del")).thenReturn(delUser);

    // ConnectorPort stubs
    lenient().when(userConnector.retrieveUserById("u1"))
            .thenReturn(new UserConnectorRecord.UserConnectorGetResponse(uc));
    lenient().when(userConnector.deleteUserById("u1"))
            .thenReturn(new UserConnectorRecord.UserConnectorDeleteResponse(ucd));
  }

  // ========== retrieveIndividual ==========
  @Test
  void retrieveIndividual_nullOrBlankId_returnsNull() {
    assertNull(useCase.retrieveIndividual(null, "POSTPAID"));
    assertNull(useCase.retrieveIndividual(" ", "PREPAID"));
  }

  @Test
  void retrieveIndividual_postpaid() {
    assertSame(indPost, useCase.retrieveIndividual("1", "POSTPAID"));
    verify(postpaid).retrieveIndividual("1");
    verifyNoMoreInteractions(prepaid);
  }

  @Test
  void retrieveIndividual_prepaid() {
    assertSame(indPre, useCase.retrieveIndividual("1", "PREPAID"));
    verify(prepaid).retrieveIndividual("1");
  }

  @Test
  void retrieveIndividual_defaultFallback_whenPostpaidNotNull() {
    // postpaid returns non-null -> ignore prepaid
    assertSame(indPre, useCase.retrieveIndividual("1", "UNKNOWN"));
    verify(postpaid).retrieveIndividual("1");
  }

  @Test
  void retrieveIndividual_defaultFallback_whenPostpaidNull() {
    when(postpaid.retrieveIndividual("2")).thenReturn(null);
    assertSame(null, useCase.retrieveIndividual("2", "UNKNOWN"));
  }

  // ========== retrieveOrganization ==========
  @Test
  void retrieveOrganization_nullOrBlank_returnsNull() {
    assertNull(useCase.retrieveOrganization(null, "X"));
    assertNull(useCase.retrieveOrganization("  ", "Y"));
  }

  @Test
  void retrieveOrganization_postpaid() {
    assertSame(orgPre, useCase.retrieveOrganization("1", " POSTPAID "));
  }

  @Test
  void retrieveOrganization_prepaid() {
    assertSame(orgPre, useCase.retrieveOrganization("1", "prepaid"));
  }

  @Test
  void retrieveOrganization_defaultFallback_whenPostpaidNotNull() {
    assertSame(orgPre, useCase.retrieveOrganization("1", "BOTH"));
  }

  @Test
  void retrieveOrganization_defaultFallback_whenPostpaidNull() {
    when(postpaid.retrieveOrganization("2")).thenReturn(null);
    assertSame(null, useCase.retrieveOrganization("2", ""));
  }

  // ========== retrieveIndividualByMsisdn ==========
  @Test
  void retrieveIndividualByMsisdn_nullOrBlank_returnsNull() {
    assertNull(useCase.retrieveIndividualByMsisdn(null, "A"));
    assertNull(useCase.retrieveIndividualByMsisdn(" ", "B"));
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
  void retrieveIndividualByMsisdn_defaultFallback_whenPostpaidNotNull() {
    assertSame(indPre, useCase.retrieveIndividualByMsisdn("m1", "BOTH"));
  }

  @Test
  void retrieveIndividualByMsisdn_defaultFallback_whenPostpaidNull() {
    when(postpaid.retrieveIndividualByCustomerdn("m2")).thenReturn(null);
    assertSame(null, useCase.retrieveIndividualByMsisdn("m2", "random"));
  }

  // ========== retrieveUserFromSCIM2 ==========
  @Test
  void retrieveUserFromSCIM2_nullOrBlank_returnsNull() {
    assertNull(useCase.retrieveUserFromSCIM2(null));
    assertNull(useCase.retrieveUserFromSCIM2(""));
  }

  @Test
  void retrieveUserFromSCIM2_byId() {
    String longId = "LONG_ID_EXCEEDING_30_CHARS_1234567890";
    assertSame(userById, useCase.retrieveUserFromSCIM2(longId));
  }

  @Test
  void retrieveUserFromSCIM2_byName() {
    assertSame(userByName, useCase.retrieveUserFromSCIM2("shortName"));
  }

  // ========== deleteUserFromSCIM2 ==========
  @Test
  void deleteUserFromSCIM2_nullOrBlank_returnsNull() {
    assertNull(useCase.deleteUserFromSCIM2(null));
    assertNull(useCase.deleteUserFromSCIM2(" "));
  }

 // ========== retrieveUserByIdFromConnector ==========
  @Test
  void retrieveUserByIdFromConnector_nullOrBlank_returnsNull() {
    assertNull(useCase.retrieveUserByIdFromConnector(null));
    assertNull(useCase.retrieveUserByIdFromConnector(""));
  }

  @Test
  void retrieveUserByIdFromConnector_valid() {
    assertSame(uc, useCase.retrieveUserByIdFromConnector("u1"));
  }

  // ========== deleteUserByIdFromConnector ==========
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
