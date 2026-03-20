package mx.att.digital.api.tmf632.application.usecase;

import mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util;
import mx.att.digital.api.tmf632.application.usecase.util.PartyQueryUseCaseUtils;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.Contact;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.IndividualTMF632;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.PartialError;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Individual;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Organization;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Request;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Response;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2User;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2UserDelete;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.tmf629.TMF629CustomResponse;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnector;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorResponse;

import mx.att.digital.api.tmf632.infrastructure.exception.ValidationResponseException;
import mx.att.digital.api.tmf632.application.port.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.TMF629CustomerConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.UserConnectorPort;
import mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632ResponseUtil;
import mx.att.digital.api.tmf632.application.usecase.util.SCIAM2Util;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyQueryUseCaseTest {

    @Mock PrepaidConnectorPort prepaid;
    @Mock PostpaidConnectorPort postpaid;
    @Mock CustomSCIM2ConnectorPort customSCIM2;
    @Mock UserConnectorPort userConnectorClient;
    @Mock TMF629CustomerConnectorPort tmf629Port;

    private PartyQueryUseCase useCase;

    @BeforeEach
    void init() {
        useCase = new PartyQueryUseCase(
                prepaid, postpaid, customSCIM2, userConnectorClient, tmf629Port
        );
    }

    // ==== retrieveIndividual ====

    @Test
    void retrieveIndividual_emptyId_returnsNull() {
        assertNull(useCase.retrieveIndividual("", "any"));
    }
    @Test
    void retrieveIndividual_prepaidSegment_usesPrepaid() {
        Individual pre = new Individual();
        when(prepaid.retrieveIndividual("ID")).thenReturn(pre);
        assertSame(pre, useCase.retrieveIndividual("ID", "PREPAID"));
    }
    @Test
    void retrieveIndividual_postpaidSegment_usesPostpaid() {
        Individual pos = new Individual();
        when(postpaid.retrieveIndividual("ID")).thenReturn(pos);
        assertSame(pos, useCase.retrieveIndividual("ID", "PoStPaId"));
    }
    @Test
    void retrieveIndividual_bothConnectorsLogic() {
        Individual a = new Individual(), b = new Individual();
        when(prepaid.retrieveIndividual("ID")).thenReturn(a);
        when(postpaid.retrieveIndividual("ID")).thenReturn(null);
        assertSame(a, useCase.retrieveIndividual("ID", "other"));

        when(prepaid.retrieveIndividual("ID")).thenReturn(null);
        when(postpaid.retrieveIndividual("ID")).thenReturn(b);
        assertSame(b, useCase.retrieveIndividual("ID", "other"));

        when(prepaid.retrieveIndividual("ID")).thenReturn(a);
        when(postpaid.retrieveIndividual("ID")).thenReturn(b);
        assertSame(a, useCase.retrieveIndividual("ID", "other"));

        when(prepaid.retrieveIndividual("ID")).thenReturn(null);
        when(postpaid.retrieveIndividual("ID")).thenReturn(null);
        assertNull(useCase.retrieveIndividual("ID", "other"));
    }

    // ==== retrieveOrganization ====

    @Test
    void retrieveOrganization_emptyId_returnsNull() {
        assertNull(useCase.retrieveOrganization("", "x"));
    }
    @Test
    void retrieveOrganization_prepaid() {
        Organization o = new Organization();
        when(prepaid.retrieveOrganization("ID")).thenReturn(o);
        assertSame(o, useCase.retrieveOrganization("ID", "prepaid"));
    }
    @Test
    void retrieveOrganization_postpaid() {
        Organization o2 = new Organization();
        when(postpaid.retrieveOrganization("ID")).thenReturn(o2);
        assertSame(o2, useCase.retrieveOrganization("ID", "POSTPAID"));
    }
    @Test
    void retrieveOrganization_bothLogic() {
        Organization x = new Organization(), y = new Organization();
        when(prepaid.retrieveOrganization("ID")).thenReturn(x);
        when(postpaid.retrieveOrganization("ID")).thenReturn(null);
        assertSame(x, useCase.retrieveOrganization("ID","other"));
        when(prepaid.retrieveOrganization("ID")).thenReturn(null);
        when(postpaid.retrieveOrganization("ID")).thenReturn(y);
        assertSame(y, useCase.retrieveOrganization("ID","other"));
        when(prepaid.retrieveOrganization("ID")).thenReturn(x);
        when(postpaid.retrieveOrganization("ID")).thenReturn(y);
        assertSame(x, useCase.retrieveOrganization("ID","other"));
        when(prepaid.retrieveOrganization("ID")).thenReturn(null);
        when(postpaid.retrieveOrganization("ID")).thenReturn(null);
        assertNull(useCase.retrieveOrganization("ID","other"));
    }

    // ==== retrieveIndividualByMsisdn ====

    @Test
    void retrieveIndividualByMsisdn_empty_returnsNull() {
        assertNull(useCase.retrieveIndividualByMsisdn("","x"));
    }
    @Test
    void retrieveIndividualByMsisdn_prepaid() {
        Individual i = new Individual();
        when(prepaid.retrieveIndividualByMdn("ms")).thenReturn(i);
        assertSame(i, useCase.retrieveIndividualByMsisdn("ms","PREPAID"));
    }
    @Test
    void retrieveIndividualByMsisdn_postpaid() {
        Individual i2 = new Individual();
        when(postpaid.retrieveIndividualByCustomerdn("ms")).thenReturn(i2);
        assertSame(i2, useCase.retrieveIndividualByMsisdn("ms","postpaid"));
    }
    @Test
    void retrieveIndividualByMsisdn_bothLogic() {
        Individual a = new Individual(), b = new Individual();
        when(prepaid.retrieveIndividualByMdn("ms")).thenReturn(a);
        when(postpaid.retrieveIndividualByCustomerdn("ms")).thenReturn(null);
        assertSame(a, useCase.retrieveIndividualByMsisdn("ms","x"));
        when(prepaid.retrieveIndividualByMdn("ms")).thenReturn(null);
        when(postpaid.retrieveIndividualByCustomerdn("ms")).thenReturn(b);
        assertSame(b, useCase.retrieveIndividualByMsisdn("ms","x"));
        when(prepaid.retrieveIndividualByMdn("ms")).thenReturn(a);
        when(postpaid.retrieveIndividualByCustomerdn("ms")).thenReturn(b);
        assertSame(a, useCase.retrieveIndividualByMsisdn("ms","x"));
        when(prepaid.retrieveIndividualByMdn("ms")).thenReturn(null);
        when(postpaid.retrieveIndividualByCustomerdn("ms")).thenReturn(null);
        assertNull(useCase.retrieveIndividualByMsisdn("ms","x"));
    }

    // ==== retrieveUser ====

    @Test
    void retrieveUser_emptyId_returnsNull() {
        assertNull(useCase.retrieveUser(""));
    }

    @Test
    void retrieveUser_scimNull_returnsNull() {
        when(customSCIM2.retrieveUserInfoByName("abc")).thenReturn(null);
        assertNull(useCase.retrieveUser("abc"));
    }

    @Test
    void retrieveUser_success_buildsViaResponseUtil() {
        String longId = "A".repeat(31);
        SCIM2User scim = new SCIM2User(); scim.setUserId("UID");
        UserConnector uc = new UserConnector();
        try (MockedStatic<SCIAM2Util> sci = mockStatic(SCIAM2Util.class);
             MockedStatic<IndividualTMF632ResponseUtil> respUtil =
                     mockStatic(IndividualTMF632ResponseUtil.class);
             MockedConstruction<IndividualTMF632ResponseUtil> ctor =
                     mockConstruction(IndividualTMF632ResponseUtil.class,
                             (mock, ctx) -> {
                                 when(mock.buildIndividualResponse(any(), any(), isNull()))
                                         .thenReturn(new IndividualTMF632());
                             })) {
            when(customSCIM2.retrieveUserInfoById(longId)).thenReturn(scim);
            when(userConnectorClient.retrieveUserById("UID")).thenReturn(uc);

            IndividualTMF632 out = useCase.retrieveUser(longId);
            assertNotNull(out);
        }
    }

    // ==== deleteUser ====

    @Test
    void deleteUser_empty_returnsNull() {
        assertNull(useCase.deleteUser(""));
    }

    @Test
    void deleteUser_shortId_andDeletedTrue_setsInactive() {
        SCIM2User scim = new SCIM2User(); scim.setUserId("U1");
        SCIM2UserDelete del = new SCIM2UserDelete();
        del.setUserId("U1"); del.setDeleted(true);

        when(customSCIM2.retrieveUserInfoById("id"))
                .thenReturn(scim);
        when(customSCIM2.deleteUserById("U1")).thenReturn(del);
        when(userConnectorClient.deleteUser("id"))
                .thenReturn(new UserConnectorResponse());

        IndividualTMF632 res = useCase.deleteUser("id");
        assertEquals("U1", res.getId());
        assertEquals("inactive", res.getStatus());
    }

    @Test
    void deleteUser_longId_andDeletedFalse_returnsEmptyIndividual() {
        String longId = "X".repeat(31);
        SCIM2UserDelete del = new SCIM2UserDelete();
        del.setUserId(longId);
        del.setDeleted(false);

        when(customSCIM2.deleteUserById(longId)).thenReturn(del);
        when(userConnectorClient.deleteUser(longId)).thenReturn(null);

        IndividualTMF632 res = useCase.deleteUser(longId);

        assertNotNull(res);
        assertNull(res.getStatus());
    }

    // ==== updateUser ====

    @Test
    void updateUser_empty_returnsNull() {
        assertNull(useCase.updateUser("", new IndividualTMF632()));
    }

    @Test
    void updateUser_success_usesPartyQueryUtils_andResponseUtil() {
        String id = "ID1";
        IndividualTMF632 req      = new IndividualTMF632();
        SCIM2User      existing  = new SCIM2User();    existing.setUserId(id);
        SCIM2User      updated   = new SCIM2User();    updated .setUserId(id);
        IndividualTMF632 built    = new IndividualTMF632();

        when(customSCIM2.retrieveUserInfoById(id)).thenReturn(existing);

        try ( var sci = mockStatic(SCIAM2Util.class);
              var pcuc = mockConstruction(PartyQueryUseCaseUtils.class,
                      (mock, ctx) -> when(mock.updateExtendedDatabase(eq(id), eq(req)))
                              .thenReturn(List.of(new PartialError()))
              );
              var cru = mockConstruction(IndividualTMF632ResponseUtil.class,
                      (mock, ctx) -> when(mock.buildIndividualResponse(any(), any(), anyList()))
                              .thenReturn(built)
              ) ) {

            lenient()
                    .when(customSCIM2.updateUserById(eq(id), any(SCIM2User.class)))
                    .thenReturn(updated);

            when(userConnectorClient.retrieveUserById(id))
                    .thenReturn(new UserConnector());

            IndividualTMF632 out = useCase.updateUser(id, req);
            assertSame(built, out);
        }
    }

    // ==== createUser ====

    @Test
    void createUser_nonBlankId_invokesAllSubsteps_andReturnsModifiedRequest() {
        IndividualTMF632 req = spy(new IndividualTMF632());
        req.setId("ID");
        req.setPartyCharacteristic(new ArrayList<>());
        Contact c = new Contact(); c.setAlias("A"); c.setContactPhone("P");
        try (MockedStatic<mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util> cid =
                     mockStatic(mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util.class)) {
            cid.when(() ->
                            mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util.getContactsFromRequest(req))
                    .thenReturn(List.of(c));
            when(tmf629Port.getUser("P")).thenReturn(List.of(new TMF629CustomResponse()));
            lenient().when(userConnectorClient.addAddressUser(any()))
                    .thenReturn(new UserConnectorResponse());
            lenient().when(userConnectorClient.addConsentsUser(any()))
                    .thenReturn(new UserConnectorResponse());
            lenient().when(userConnectorClient.addContactsUser(any()))
                    .thenReturn(new UserConnectorResponse());

            IndividualTMF632 out = useCase.createUser("role", req);
            assertSame(req, out);
            assertFalse(out.getPartialErrors().isEmpty());
        }
    }

    @Test
    void createUser_blankId_successAndThrowsOnConnectorFailure() {
        final IndividualTMF632 req = spy(new IndividualTMF632());
        req.setPartyCharacteristic(new ArrayList<>());      // evito NPE en req

        SCIM2Request cr = new SCIM2Request();
        SCIM2User crUser = new SCIM2User();
        crUser.setPhone("P");                                // teléfono para que no sea null
        cr.setUser(crUser);

        SCIM2Response resp = new SCIM2Response();
        resp.setUser(new SCIM2User());
        resp.getUser().setUserId("U");

        when(customSCIM2.addUser(cr)).thenReturn(resp);

        try (var sci = mockStatic(SCIAM2Util.class);
             var cid = mockStatic(IndividualTMF632Util.class);
             var cru = mockConstruction(IndividualTMF632ResponseUtil.class) ) {

            sci.when(() -> SCIAM2Util.getCIAMRequestToCreate(req)).thenReturn(cr);
            cid.when(() -> IndividualTMF632Util.getContactsFromRequest(req))
                    .thenReturn(Collections.emptyList());

            when(userConnectorClient.createUser(any())).thenReturn(null);
            assertThrows(ValidationResponseException.class,
                    () -> useCase.createUser("role", req));

            when(userConnectorClient.createUser(any()))
                    .thenReturn(new UserConnectorResponse());

            final IndividualTMF632 req2 = spy(new IndividualTMF632());
            req2.setPartyCharacteristic(new ArrayList<>());  // ¡no te olvides de este set!
            sci.when(() -> SCIAM2Util.getCIAMRequestToCreate(req2)).thenReturn(cr);
            cid.when(() -> IndividualTMF632Util.getContactsFromRequest(req2))
                    .thenReturn(Collections.emptyList());

            IndividualTMF632 ok = useCase.createUser("role", req2);
            assertEquals("U", ok.getId());
        }
    }
}
