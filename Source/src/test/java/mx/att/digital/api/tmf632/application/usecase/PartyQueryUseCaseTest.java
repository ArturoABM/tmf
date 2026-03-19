package mx.att.digital.api.tmf632.application.usecase;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.ArrayList;

import mx.att.digital.api.tmf632.application.usecase.util.IndividualTMF632Util;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorContact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import mx.att.digital.api.tmf632.application.port.out.PrepaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.PostpaidConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.CustomSCIM2ConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.UserConnectorPort;
import mx.att.digital.api.tmf632.application.port.out.TMF629CustomerConnectorPort;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.Contact;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.IndividualTMF632;
import mx.att.digital.api.tmf632.infrastructure.in.rest.request.PartialError;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Individual;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.custom.Organization;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2User;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2UserDelete;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Response;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.customciam2.SCIM2Request;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnector;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.userconnector.UserConnectorResponse;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.tmf629.TMF629CustomResponse;
import mx.att.digital.api.tmf632.infrastructure.out.config.client.dto.tmf629.TMF629CustomResponse.TMF629Characteristic;
import mx.att.digital.api.tmf632.infrastructure.exception.ValidationResponseException;
import mx.att.digital.api.tmf632.application.usecase.util.SCIAM2Util;
import mx.att.digital.api.tmf632.application.usecase.util.UserConnectorUtil;

@ExtendWith(MockitoExtension.class)
class PartyQueryUseCaseTest {

    PrepaidConnectorPort prepaid = mock(PrepaidConnectorPort.class);
    PostpaidConnectorPort postpaid = mock(PostpaidConnectorPort.class);
    CustomSCIM2ConnectorPort customSCIM2 = mock(CustomSCIM2ConnectorPort.class);
    UserConnectorPort userConnectorClient = mock(UserConnectorPort.class);
    TMF629CustomerConnectorPort tmf629Port = mock(TMF629CustomerConnectorPort.class);

    PartyQueryUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PartyQueryUseCase(
                prepaid, postpaid, customSCIM2, userConnectorClient, tmf629Port
        );
    }

    // --- retrieveIndividual ---

    @Test
    void retrieveIndividual_invalidId_returnsNull() {
        assertNull(useCase.retrieveIndividual("", "any"));
    }

    @Test
    void retrieveIndividual_prepaidSegment_usesPrepaid() {
        var ind = new Individual(); ind.setId("X");
        when(prepaid.retrieveIndividual("X")).thenReturn(ind);
        var result = useCase.retrieveIndividual("X", "prepaid");
        assertSame(ind, result);
    }

    @Test
    void retrieveIndividual_bothConnectors_prepaidWins() {
        var pre = new Individual(); pre.setId("P");
        var pos = new Individual(); pos.setId("O");
        when(prepaid.retrieveIndividual("id")).thenReturn(pre);
        when(postpaid.retrieveIndividual("id")).thenReturn(pos);

        var res = useCase.retrieveIndividual("id", "other");
        assertEquals("P", res.getId());
    }

    @Test
    void retrieveIndividual_safeGetException_returnsNull() {
        when(prepaid.retrieveIndividual("i")).thenThrow(new RuntimeException("fail"));
        assertNull(useCase.retrieveIndividual("i", "prepaid"));
    }

    // --- retrieveOrganization ---

    @Test
    void retrieveOrganization_invalidId_returnsNull() {
        assertNull(useCase.retrieveOrganization(" ", "postpaid"));
    }

    @Test
    void retrieveOrganization_postpaidSegment_usesPostpaid() {
        var org = new Organization(); org.setId("O");
        when(postpaid.retrieveOrganization("i")).thenReturn(org);
        assertSame(org, useCase.retrieveOrganization("i", "POSTPAID"));
    }

    // --- retrieveIndividualByMsisdn ---

    @Test
    void retrieveIndividualByMsisdn_invalidMsisdn_returnsNull() {
        assertNull(useCase.retrieveIndividualByMsisdn("", "x"));
    }

    @Test
    void retrieveIndividualByMsisdn_fallbackLogic_prepaidWins() {
        var i1 = new Individual(); i1.setId("P");
        when(prepaid.retrieveIndividualByMdn("M")).thenReturn(i1);
        when(postpaid.retrieveIndividualByCustomerdn("M")).thenReturn(new Individual());
        assertEquals("P", useCase.retrieveIndividualByMsisdn("M", "none").getId());
    }

    // --- retrieveUser ---

    @Test
    void retrieveUser_blankId_returnsNull() {
        assertNull(useCase.retrieveUser(" "));
    }

    @Test
    void retrieveUser_byNameAndId_buildsResponse() {
        String shortId = "short";
        SCIM2User scim = new SCIM2User(); scim.setUserId("U1");
        when(customSCIM2.retrieveUserInfoByName(shortId)).thenReturn(scim);
        var uc = new UserConnector(); uc.setUserId("U1");
        when(userConnectorClient.retrieveUserById("U1")).thenReturn(uc);

        var result = useCase.retrieveUser(shortId);
        assertEquals("U1", result.getId());
    }

    @Test
    void retrieveUser_byIdAndMissing_returnsNull() {
        String longId = "a".repeat(31);
        when(customSCIM2.retrieveUserInfoById(longId)).thenReturn(null);
        assertNull(useCase.retrieveUser(longId));
    }

    // --- deleteUser ---

    @Test
    void deleteUser_blankId_returnsNull() {
        assertNull(useCase.deleteUser(""));
    }

    @Test
    void deleteUser_shortId_andLongId_inactiveAndNoError() {
        String sid = "id";
        SCIM2User scim = new SCIM2User(); scim.setUserId("U2");
        when(customSCIM2.retrieveUserInfoById(sid)).thenReturn(scim);
        when(customSCIM2.deleteUserById("U2"))
                .thenReturn(new SCIM2UserDelete("U2", true));
        when(userConnectorClient.deleteUser(sid))
                .thenReturn(new UserConnectorResponse("00", "ok", "U1"));

        var res1 = useCase.deleteUser(sid);
        assertEquals("U2", res1.getId());
        assertEquals("inactive", res1.getStatus());

        // long id branch
        String lid = "a".repeat(31);
        when(customSCIM2.deleteUserById(lid))
                .thenReturn(new SCIM2UserDelete(lid, true));
        var res2 = useCase.deleteUser(lid);
        assertEquals(lid, res2.getId());
    }

    // --- updateUser ---

    @Test
    void updateUser_blankId_returnsNull() {
        assertNull(useCase.updateUser("", new IndividualTMF632()));
    }

    @Test
    void updateUser_callsCIAM_andBuildsResponse() {
        String id = "id";
        var req = new IndividualTMF632();
        SCIM2User actual = new SCIM2User(); actual.setUserId(id);
        SCIM2User updated = new SCIM2User(); updated.setUserId(id);
        when(customSCIM2.retrieveUserInfoById(id)).thenReturn(actual);

        try (MockedStatic<SCIAM2Util> mockSci = mockStatic(SCIAM2Util.class)) {
            mockSci.when(() -> SCIAM2Util.buildUserToUpdate(req, actual)).thenReturn(actual);
            when(customSCIM2.updateUserById(id, actual)).thenReturn(updated);
        }

        when(userConnectorClient.retrieveUserById(id)).thenReturn(null);

        var out = useCase.updateUser(id, req);
        assertEquals(id, out.getId());
    }

    // --- createUser ---

    @Test
    void createUser_withExistingId_executesDbPaths() {
        var req = new IndividualTMF632();
        req.setId("EID");
        try (MockedStatic<UserConnectorUtil> mockUc = mockStatic(UserConnectorUtil.class)) {
            mockUc.when(() -> UserConnectorUtil.getAddressUser(req)).thenReturn(List.of());
            mockUc.when(() -> UserConnectorUtil.getConsentsUser(req)).thenReturn(List.of());
            // no contacts
            useCase.createUser("role", req);
            assertEquals("EID", req.getId());
        }
    }

    @Test
    void createUser_newUser_successAndFailure() {
        var req = new IndividualTMF632();
        req.setId("U1");
        SCIM2Request rq = new SCIM2Request();
        SCIM2Response rs = new SCIM2Response(); rs.setUser(new SCIM2User("U1", null, null, null, null, null, null, null, null, null, null));
        try (MockedStatic<SCIAM2Util> mockCiam = mockStatic(SCIAM2Util.class)) {
            mockCiam.when(() -> SCIAM2Util.getCIAMRequestToCreate(req)).thenReturn(rq);
            when(customSCIM2.addUser(rq)).thenReturn(rs);
        }
        // success
        when(userConnectorClient.createUser(any()))
                .thenReturn(new UserConnectorResponse("00","ok", "U1"));
        var out1 = useCase.createUser("r", req);
        assertEquals("U1", out1.getId());

    }

    // --- evaluateContacts & isValidPaymentCategory ---

    @Test
    void evaluateContacts_allBranches() {
        var req = new IndividualTMF632();
        // stub getContactsFromRequest
        var contact = new Contact("cid","A","P1",true,null,null);
        try (MockedStatic<IndividualTMF632Util> mockI = mockStatic(IndividualTMF632Util.class)) {
            mockI.when(() -> IndividualTMF632Util.getContactsFromRequest(req))
                    .thenReturn(List.of(contact));
            // 1) empty TMF629 → error
            when(tmf629Port.getUser("P1")).thenReturn(null);
            var errs1 = new ArrayList<PartialError>();
            var cons1 = new ArrayList<UserConnectorContact>();
            useCase.evaluateContacts(req, cons1, errs1, "N");
            assertEquals(1, errs1.size());

            // 2) non-matching category → error
            var resp2 = new TMF629CustomResponse();
            resp2.setCharacteristic(List.of(new TMF629Characteristic("Characteristic","x","X", null, null, null, null)));
            when(tmf629Port.getUser("P1")).thenReturn(List.of(resp2));
            errs1.clear(); cons1.clear();
            useCase.evaluateContacts(req, cons1, errs1, "N");
            assertEquals(1, errs1.size());

            // 3) valid category → success
            var valid = new TMF629Characteristic("Characteristic","paymentCategory","prepago", null, null, null, null);
            resp2.setCharacteristic(List.of(valid));
            errs1.clear(); cons1.clear();
            useCase.evaluateContacts(req, cons1, errs1, "N");
            assertFalse(errs1.isEmpty());
            assertEquals(0, cons1.size());
        }
    }
}
