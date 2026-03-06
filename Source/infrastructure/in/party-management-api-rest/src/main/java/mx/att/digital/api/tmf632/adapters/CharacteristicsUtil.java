package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Characteristics util.
 */
public class CharacteristicsUtil {


    private List<Map<String, Object>> buildListConsents(List<ConsentDomain> lstConsentDomain){
            List<Map<String, Object>>  lstConsents = new ArrayList<>();
            Consent consent;
            for(ConsentDomain cd : lstConsentDomain){
                consent = new Consent();
                consent.setConsentId(cd.getConsentId());
                consent.setConsentType(cd.getConsentType());
                consent.setCreatedAt(cd.getCreatedAt());
                consent.setStatus(cd.getStatus());
                consent.setUpdatedAt(cd.getUpdatedAt());
                lstConsents.add(toMap(consent, consent.getClass()));
            }
        return lstConsents;
    }

    private List<Map<String, Object>>  buildListContacts(List<ContactDomain> lstContactDomain){
            List<Map<String, Object>> lstContacts = new ArrayList<>();
            Contact contact;
            for(ContactDomain cm : lstContactDomain){
                contact = new Contact();
                contact.setAlias(cm.getAlias());
                contact.setContactId(cm.getContactId());
                contact.setContactPhone(cm.getContactPhone());
                contact.setCreatedAt(cm.getCreatedAt());
                contact.setIsActive(cm.getIsActive());
                contact.setUpdatedAt(cm.getUpdatedAt());
                lstContacts.add(toMap(contact, contact.getClass()));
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
        for(AbstractCharacteristicDomain chDomain : individualDomain.getPartyCharacteristic()){
            if("avatarPicture".equals(chDomain.getName()) ||
               "password".equals(chDomain.getName()) ||
               "userName".equals(chDomain.getName())){
                if(!((StringCharacteristicDomain)chDomain).getValue().isEmpty()){
                    StringCharacteristic strChar = new StringCharacteristic();
                    strChar.setName(chDomain.getName());
                    strChar.setType(chDomain.getType());
                    strChar.setValueType(chDomain.getValueType());
                    strChar.setValue(((StringCharacteristicDomain)chDomain).getValue());
                    partyCharacteristics.add(strChar);
                }
            }

            if("interestingItem".equals(chDomain.getName())){
                if(!((StringArrayCharacteristicDomain)chDomain).getValue().isEmpty()){
                    StringArrayCharacteristic arryStrChar = new StringArrayCharacteristic();
                    arryStrChar.setName(chDomain.getName());
                    arryStrChar.setType(chDomain.getType());
                    arryStrChar.setValueType(chDomain.getValueType());
                    arryStrChar.setValue(((StringArrayCharacteristicDomain)chDomain).getValue());
                    partyCharacteristics.add(arryStrChar);
                }
            }

            if("consents".equals(chDomain.getName())){
                if(!((ConsentArrayCharacteristicsDomain)chDomain).getValue().isEmpty()){
                    ObjectArrayCharacteristic consent = new ObjectArrayCharacteristic();
                    consent.setName(chDomain.getName());
                    consent.setType(chDomain.getType());
                    consent.setValueType(chDomain.getValueType());
                    consent.setValue(buildListConsents(((ConsentArrayCharacteristicsDomain)chDomain).getValue()));
                    partyCharacteristics.add(consent);
                }
            }
            if("contacts".equals(chDomain.getName())){
                if(!((ContactArrayCharacteristicsDomain)chDomain).getValue().isEmpty()){
                    ObjectArrayCharacteristic contact = new ObjectArrayCharacteristic();
                    contact.setName(chDomain.getName());
                    contact.setType(chDomain.getType());
                    contact.setValueType(chDomain.getValueType());
                    contact.setValue(buildListContacts(((ContactArrayCharacteristicsDomain)chDomain).getValue()));
                    partyCharacteristics.add(contact);
                }
            }
        }

        return partyCharacteristics;
    }

    private Map<String, Object> toMap(Object consent,  Class<?> clazz) {
            Map<String, Object> result = new LinkedHashMap<>();
            if (consent == null) {
                return result;
            }

            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    result.put(field.getName(), field.get(consent));
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Cannot access field " + field.getName(), e);
                }
            }
            return result;
    }

}
