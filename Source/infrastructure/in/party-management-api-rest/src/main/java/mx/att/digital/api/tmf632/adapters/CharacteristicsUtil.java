package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The type Characteristics util.
 */
public class CharacteristicsUtil {

    private List<Map<String, Consent>> buildListConsents(List<ConsentDomain> lstConsentDomain){
        List<Map<String, Consent>> lstConsents =new ArrayList<>();
        Consent consent;
        for(ConsentDomain cd : lstConsentDomain){
            consent = new Consent();
            consent.setConsentId(cd.getConsentId());
            consent.setConsentType(cd.getConsentType());
            consent.setCreatedAt(cd.getCreatedAt());
            consent.setStatus(cd.getStatus());
            consent.setUpdatedAt(cd.getUpdatedAt());
            lstConsents.add(Map.of(consent.getConsentId(), consent));
        }
        return lstConsents;
    }

    private List<Map<String, Contact>>  buildListContacts(List<ContactDomain> lstContactDomain){
        List<Map<String, Contact>> lstContacts = new ArrayList<>();
        Contact contact;
        for(ContactDomain cm : lstContactDomain){
            contact = new Contact();
            contact.setAlias(cm.getAlias());
            contact.setContactId(cm.getContactId());
            contact.setContactPhone(cm.getContactPhone());
            contact.setCreatedAt(cm.getCreatedAt());
            contact.setIsActive(cm.getIsActive());
            contact.setUpdatedAt(cm.getUpdatedAt());
            lstContacts.add(Map.of(contact.getContactId(), contact));
        }
        return lstContacts;
    }

    /**
     * Build party characteristic request list.
     *
     * @param individualDomain the individual domain
     * @return the list
     */
    public List<AbstractPartyCharacteristicRequest> buildPartyCharacteristicRequest
                                                      (IndividualNewDomain individualDomain){
        List<AbstractPartyCharacteristicRequest> partyCharacteristics = new ArrayList<>();
        Object characteristic = null;
        for(AbstractCharacteristicDomain chDomain : individualDomain.getPartyCharacteristic()){
            if("avatarPicture".equals(chDomain.getName())){
                StringCharacteristic strChar = new StringCharacteristic();
                strChar.setName(chDomain.getName());
                strChar.setType(chDomain.getType());
                strChar.setValueType(chDomain.getValueType());
                strChar.setValue(((StringCharacteristicDomain)chDomain).getValue());
                characteristic = strChar;
            }

            if("interestingItem".equals(chDomain.getName())){
                StringArrayCharacteristic arryStrChar = new StringArrayCharacteristic();
                arryStrChar.setName(chDomain.getName());
                arryStrChar.setType(chDomain.getType());
                arryStrChar.setValueType(chDomain.getValueType());
                arryStrChar.setValue(((StringArrayCharacteristicDomain)chDomain).getValue());
                characteristic = arryStrChar;
            }

            if("consents".equals(chDomain.getName())){
                ConsentArrayCharacteristic consent = new ConsentArrayCharacteristic();
                consent.setName(chDomain.getName());
                consent.setType(chDomain.getType());
                consent.setValueType(chDomain.getValueType());
                consent.setValue(buildListConsents(((ConsentArrayCharacteristicsDomain)chDomain).getValue()));
                characteristic = consent;
            }
            if("contacts".equals(chDomain.getName())){
                ContactArrayCharacteristic contact = new ContactArrayCharacteristic();
                contact.setName(chDomain.getName());
                contact.setType(chDomain.getType());
                contact.setValueType(chDomain.getValueType());
                contact.setValue(buildListContacts(((ContactArrayCharacteristicsDomain)chDomain).getValue()));
                characteristic = contact;
            }
        }
        if(characteristic!=null) {
            partyCharacteristics.add((AbstractPartyCharacteristicRequest) characteristic);
        }
        return partyCharacteristics;
    }
}
