package mx.att.digital.api.tmf632.adapters;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The type Tmf 632 characteristics util.
 */
public class TMF632CharacteristicsUtil {

    private ObjectMapper mapper;

    /**
     * Build party characteristic request list.
     *
     * @param individualTMF632 the individual tmf 632
     * @return the list
     */
    List<AbstractCharacteristicDomain> buildPartyCharacteristicRequest(IndividualTMF632 individualTMF632){
        List<AbstractCharacteristicDomain> partyCharacteristics = new ArrayList<>();
        for(AbstractPartyCharacteristicRequest ach : individualTMF632.getPartyCharacteristic()){
            if("avatarPicture".equals(ach.getName()) ||
                "password".equals(ach.getName())){
                StringCharacteristicDomain strChar = new StringCharacteristicDomain();
                strChar.setName(ach.getName());
                strChar.setType(ach.getType());
                strChar.setValueType(ach.getValueType());
                strChar.setValue(((StringCharacteristic)ach).getValue());
                partyCharacteristics.add(strChar);
            }

            if("interestingItem".equals(ach.getName())){
                StringArrayCharacteristicDomain arryStrChar = new StringArrayCharacteristicDomain();
                arryStrChar.setName(ach.getName());
                arryStrChar.setType(ach.getType());
                arryStrChar.setValueType(ach.getValueType());
                arryStrChar.setValue(((StringArrayCharacteristic)ach).getValue());
                partyCharacteristics.add(arryStrChar);
            }

            if("consents".equals(ach.getName())){
                List<Map<String, Object>> lstObjects = ((ObjectArrayCharacteristic)ach).getValue();
                if(lstObjects.toString().contains("@op")){
                    RemoveCharacteristicDomain removeCh = new RemoveCharacteristicDomain();
                    removeCh.setName(ach.getName());
                    removeCh.setValue(buildListRemove(lstObjects));
                    partyCharacteristics.add(removeCh);
                }
                else{
                    ConsentArrayCharacteristicsDomain consent = new ConsentArrayCharacteristicsDomain();
                    consent.setName(ach.getName());
                    consent.setType(ach.getType());
                    consent.setValueType(ach.getValueType());
                    consent.setValue(buildListConsents(((ObjectArrayCharacteristic)ach).getValue()));
                    partyCharacteristics.add(consent);
                }

            }
            if("contacts".equals(ach.getName())){
                List<Map<String, Object>> lstObjecs = ((ObjectArrayCharacteristic)ach).getValue();
                if(lstObjecs.toString().contains("@op")){
                    RemoveCharacteristicDomain removeCh = new RemoveCharacteristicDomain();
                    removeCh.setName(ach.getName());
                    removeCh.setValue(buildListRemove(lstObjecs));
                    partyCharacteristics.add(removeCh);
                }else{
                    ContactArrayCharacteristicsDomain contact = new ContactArrayCharacteristicsDomain();
                    contact.setName(ach.getName());
                    contact.setType(ach.getType());
                    contact.setValueType(ach.getValueType());
                    contact.setValue(buildListContacts(((ObjectArrayCharacteristic)ach).getValue()));
                    partyCharacteristics.add(contact);
                }
            }
        }
        return partyCharacteristics;
    }

    private List<RemoveDomain> buildListRemove(List<Map<String, Object>> lstRemove){
            List<RemoveDomain> lstRemoveDomain = new ArrayList<>();
            List<RemoveItemDomain> lstItemDomain;    
            mapper = new ObjectMapper();
            RemoveDomain removeDomain;
            RemoveItemDomain removeItemDomain; 
            Remove remove;
            for(Map<String, Object> mapRemove  : lstRemove){
                removeDomain = new RemoveDomain();
                remove = mapper.convertValue(mapRemove, Remove.class);
                lstItemDomain = new ArrayList<>();
                for(RemoveItem rItem : remove.getItems()){
                    removeItemDomain = new RemoveItemDomain();
                    removeItemDomain.setConsentId(rItem.getConsentId());
                    removeItemDomain.setContactId(rItem.getContactId());
                    lstItemDomain.add(removeItemDomain);
                }
                removeDomain.setOperation(remove.getOperation());
                removeDomain.setItems(lstItemDomain);
                lstRemoveDomain.add(removeDomain);
            }
            return lstRemoveDomain;
        
    }
    /**
     * Build list consents list.
     *
     * @param lstConsents the lst consents
     * @return the list
     */
    private List<ConsentDomain> buildListConsents(List<Map<String, Object>> lstConsents){
        List<ConsentDomain> lstConsentsDomain = new ArrayList<>();
        mapper = new ObjectMapper();
        ConsentDomain consentDomain;
        Consent consent;
        for(Map<String, Object> mapConsent : lstConsents){
            consentDomain = new ConsentDomain();
            consent = mapper.convertValue(mapConsent, Consent.class);
            consentDomain.setConsentId(consent.getConsentId());
            consentDomain.setConsentType(consent.getConsentType());
            consentDomain.setCreatedAt(consent.getCreatedAt());
            consentDomain.setStatus(consent.getStatus());
            consentDomain.setUpdatedAt(consent.getUpdatedAt());
            lstConsentsDomain.add(consentDomain);
        }
        return lstConsentsDomain;
    }

    /**
     * Build list contacts list.
     *
     * @param lstContacts the lst contacts
     * @return the list
     */
    private List<ContactDomain> buildListContacts(List<Map<String, Object>> lstContacts){
        List<ContactDomain> lstContactsDomain = new ArrayList<>();
        mapper = new ObjectMapper();
        ContactDomain contactDomain;
        Contact contact;
        for(Map<String, Object> mapContact : lstContacts){
            contactDomain = new ContactDomain();
            contact = mapper.convertValue(mapContact, Contact.class);
            contactDomain.setAlias(contact.getAlias());
            contactDomain.setContactId(contact.getContactId());
            contactDomain.setContactPhone(contact.getContactPhone());
            contactDomain.setCreatedAt(contact.getCreatedAt());
            contactDomain.setIsActive(contact.getIsActive());
            contactDomain.setUpdatedAt(contact.getUpdatedAt());
            lstContactsDomain.add(contactDomain);
        }
        return lstContactsDomain;
    }
}
