package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import mx.att.digital.api.tmf632.models.IndividualTMF632;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyDomainUtilTest {

    private IndividualTMF632 tmf;
    private PartyDomainUtil util;

    @BeforeEach
    void setUp() {
        tmf = mock(IndividualTMF632.class);
        util = new PartyDomainUtil(tmf);
    }

    @Test
    void individualReqToIndividualNewDomain_withNullLists_onlyBasicsSet() {
        when(tmf.getId()).thenReturn("ID0");
        when(tmf.getType()).thenReturn("T0");
        when(tmf.getBaseType()).thenReturn("B0");
        when(tmf.getBirthDate()).thenReturn("BD0");
        when(tmf.getGivenName()).thenReturn("G0");
        when(tmf.getPreferredGivenName()).thenReturn("PG0");
        when(tmf.getFamilyName()).thenReturn("F0");
        when(tmf.getFullName()).thenReturn("G0 F0");
        when(tmf.getStatus()).thenReturn("S0");
        when(tmf.getPartyCharacteristic()).thenReturn(null);
        when(tmf.getContactMedium()).thenReturn(null);

        IndividualNewDomain dom = util.individualReqToIndividualNewDomain();

        assertEquals("ID0", dom.getId());
        assertEquals("/partyManagement/v5/individual/ID0", dom.getHref());
        assertEquals("T0", dom.getType());
        assertEquals("B0", dom.getBaseType());
        assertEquals("BD0", dom.getBirthDate());
        assertEquals("G0", dom.getGivenName());
        assertEquals("PG0", dom.getPreferredGivenName());
        assertEquals("F0", dom.getFamilyName());
        assertEquals("G0 F0", dom.getFullName());
        assertEquals("S0", dom.getStatus());
        // lists should be empty, not null
        assertNull(dom.getContactMedium());
        assertNull(dom.getPartyCharacteristic());
        
    }

    @Test
    void buildListConsents_andBuildListContacts_andFullMapping() {
        // arrange basic TMF fields
        when(tmf.getId()).thenReturn("ID1");
        when(tmf.getType()).thenReturn("TP");
        when(tmf.getBaseType()).thenReturn("BP");
        when(tmf.getBirthDate()).thenReturn("BD1");
        when(tmf.getGivenName()).thenReturn("GN");
        when(tmf.getPreferredGivenName()).thenReturn("PG");
        when(tmf.getFamilyName()).thenReturn("FN");
        when(tmf.getFullName()).thenReturn("GN FN");
        when(tmf.getStatus()).thenReturn("ST");

        // arrange one ContactMedium model
        ContactMedium cm = new ContactMedium();
        cm.setId("CM1");
        cm.setType("TypeCM");
        cm.setPreferred(true);
        cm.setMediumType("MT");
        cm.setPhoneNumber("PN");
        cm.setEmailAddress("EA");
        ValidFor vf = new ValidFor();
        vf.setStartDateTime("VS");
        vf.setEndtDateTime("VE");
        cm.setValidFor(vf);
        cm.setCity("CTY");
        cm.setPostCode("PC");
        cm.setStreet1("S1");
        MediumCharacteristic mcModel = new MediumCharacteristic();
        mcModel.setType("MCT");
        mcModel.setReference("REF");
        mcModel.setNeighborhood("NBH");
        mcModel.setMunicipality("MUN");
        cm.setMediumCharacteristic(mcModel);
        when(tmf.getContactMedium()).thenReturn(List.of(cm));

        // arrange partyCharacteristic: avatarPicture
        StringCharacteristic sc = new StringCharacteristic();
        sc.setName("avatarPicture");
        sc.setType("SC");
        sc.setValueType("string");
        sc.setValue("URL");

        // interestingItem
        StringArrayCharacteristic sa = new StringArrayCharacteristic();
        sa.setName("interestingItem");
        sa.setType("SAC");
        sa.setValueType("array");
        sa.setValue(List.of("a","b"));

        // consents via ObjectArrayCharacteristic (maps → ConsentDomain)
        Map<String,Object> consentMap = Map.of(
            "consentId","C1",
            "consentType","CT1",
            "createdAt","CAt",
            "status","S",
            "updatedAt","UAt"
        );
        ObjectArrayCharacteristic oc1 = new ObjectArrayCharacteristic();
        oc1.setName("consents");
        oc1.setType("OAC");
        oc1.setValueType("array");
        oc1.setValue(List.of(consentMap));

        // contacts via ObjectArrayCharacteristic (maps → ContactDomain)
        Map<String,Object> contactMap = Map.of(
            "alias","A1",
            "contactId","CID",
            "contactPhone","CP",
            "createdAt","CAt2",
            "isActive", true,
            "updatedAt","UAt2"
        );
        ObjectArrayCharacteristic oc2 = new ObjectArrayCharacteristic();
        oc2.setName("contacts");
        oc2.setType("OAC2");
        oc2.setValueType("array");
        oc2.setValue(List.of(contactMap));

        when(tmf.getPartyCharacteristic()).thenReturn(List.of(sc, sa, oc1, oc2));

        // act
        IndividualNewDomain dom = util.individualReqToIndividualNewDomain();

        // assert contactMediumDomain
        List<ContactMediumDomain> cmdList = dom.getContactMedium();
        assertEquals(1, cmdList.size());
        ContactMediumDomain dcm = cmdList.get(0);
        assertEquals("CM1", dcm.getId());
        assertEquals("TypeCM", dcm.getType());
        assertTrue(dcm.getPreferred());
        assertEquals("MT", dcm.getMediumType());
        assertEquals("PN", dcm.getPhoneNumber());
        assertEquals("EA", dcm.getEmailAddress());
        assertNotNull(dcm.getValidFor());
        assertEquals("VS", dcm.getValidFor().getStartDateTime());
        assertEquals("VE", dcm.getValidFor().getEndtDateTime());
        assertEquals("CTY", dcm.getCity());
        assertEquals("PC", dcm.getPostCode());
        assertEquals("S1", dcm.getStreet1());
        assertNotNull(dcm.getMediumCharacteristic());
        assertEquals("MCT", dcm.getMediumCharacteristic().getType());
        assertEquals("REF", dcm.getMediumCharacteristic().getReference());
        assertEquals("NBH", dcm.getMediumCharacteristic().getNeighborhood());
        assertEquals("MUN", dcm.getMediumCharacteristic().getMunicipality());

        // assert partyCharacteristicDomain
        List<AbstractCharacteristicDomain> pcd = dom.getPartyCharacteristic();
        assertEquals(4, pcd.size());

        // avatarPicture
        StringCharacteristicDomain scd = (StringCharacteristicDomain) pcd.get(0);
        assertEquals("avatarPicture", scd.getName());
        assertEquals("URL", scd.getValue());

        // interestingItem
        StringArrayCharacteristicDomain sad =
            (StringArrayCharacteristicDomain) pcd.get(1);
        assertEquals(List.of("a","b"), sad.getValue());

        // consents
        ConsentArrayCharacteristicsDomain cad =
           (ConsentArrayCharacteristicsDomain) pcd.get(2);
        List<ConsentDomain> cdoms = cad.getValue();
        assertEquals(1, cdoms.size());
        assertEquals("C1", cdoms.get(0).getConsentId());

        // contacts
        ContactArrayCharacteristicsDomain cad2 =
           (ContactArrayCharacteristicsDomain) pcd.get(3);
        List<ContactDomain> ctDom = cad2.getValue();
        assertEquals(1, ctDom.size());
        assertEquals("CID", ctDom.get(0).getContactId());
    }
}
