package mx.att.digital.api.tmf632.adapters;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.AbstractPartyCharacteristicRequest;
import mx.att.digital.api.tmf632.models.Consent;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentDomain;
import mx.att.digital.api.tmf632.models.Contact;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactDomain;
import mx.att.digital.api.tmf632.models.ContactMedium;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.IndividualTMF632;
import mx.att.digital.api.tmf632.models.MediumCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ObjectArrayCharacteristic;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristic;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristic;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ValidForDomain;


@Slf4j
public class PartyDomainUtil {


    private IndividualTMF632 individualTMF632;
    private ObjectMapper mapper;

    /**
     * Constructor
     * @param userConnector
     * **/
    public PartyDomainUtil(IndividualTMF632 individualTMF632) {
        this.individualTMF632 = individualTMF632;
    }

    public IndividualNewDomain individualReqToIndividualNewDomain(){
           IndividualNewDomain individualDomain = new IndividualNewDomain();

           individualDomain.setId(individualTMF632.getId());
           individualDomain.setHref("/partyManagement/v5/individual/"+individualTMF632.getId());
           individualDomain.setType(individualTMF632.getType());
           individualDomain.setBaseType(individualTMF632.getBaseType());
           individualDomain.setBirthDate(individualTMF632.getBirthDate());
           individualDomain.setGivenName(individualTMF632.getGivenName());
           individualDomain.setPreferredGivenName(individualTMF632.getPreferredGivenName());
           individualDomain.setFamilyName(individualTMF632.getFamilyName());
           individualDomain.setFullName(individualTMF632.getFullName());
           individualDomain.setStatus(individualTMF632.getStatus());
           if(individualTMF632.getPartyCharacteristic() != null){
              individualDomain.setPartyCharacteristic(buildPartyCharacteristicRequest());
           }
           if(individualTMF632.getContactMedium() != null){
              individualDomain.setContactMedium(buildContactMediumDomain());
           }
          
           return individualDomain;
    }

    List<ConsentDomain> buildListConsents(List<Map<String, Object>> lstConsents){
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

    List<ContactDomain> buildListContacts(List<Map<String, Object>> lstContacts){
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


    private  List<ContactMediumDomain> buildContactMediumDomain() {
      List<ContactMediumDomain> contactMediumDomain = new ArrayList<>();
      ContactMediumDomain contactMedDomain;
      ValidForDomain validForDomain;
      MediumCharacteristicDomain mediumCharacteristic;
      
      for(ContactMedium cm : individualTMF632.getContactMedium()){
            contactMedDomain = new ContactMediumDomain();
            contactMedDomain.setId(cm.getId());
            contactMedDomain.setType(cm.getType());
            contactMedDomain.setPreferred(cm.getPreferred());
            contactMedDomain.setMediumType(cm.getMediumType());
            contactMedDomain.setPhoneNumber(cm.getPhoneNumber());
            contactMedDomain.setEmailAddress(cm.getEmailAddress());
            if(cm.getValidFor() != null){
              validForDomain = new ValidForDomain();
              validForDomain.setStartDateTime(cm.getValidFor().getStartDateTime()); 
              validForDomain.setEndtDateTime(cm.getValidFor().getEndtDateTime());  
              contactMedDomain.setValidFor(validForDomain);
            }
            contactMedDomain.setCity(cm.getCity());
            contactMedDomain.setPostCode(cm.getPostCode());
            contactMedDomain.setStreet1(cm.getStreet1());
            
            if(cm.getMediumCharacteristic() != null){
                mediumCharacteristic = new MediumCharacteristicDomain();
                mediumCharacteristic.setType(cm.getMediumCharacteristic().getType());
                mediumCharacteristic.setReference(cm.getMediumCharacteristic().getReference());
                mediumCharacteristic.setNeighborhood(cm.getMediumCharacteristic().getNeighborhood());
                mediumCharacteristic.setMunicipality(cm.getMediumCharacteristic().getMunicipality());
                contactMedDomain.setMediumCharacteristic(mediumCharacteristic);
            }
            contactMediumDomain.add(contactMedDomain);
        }
        return contactMediumDomain;
  }

  List<AbstractCharacteristicDomain> buildPartyCharacteristicRequest(){
          List<AbstractCharacteristicDomain> partyCharacteristics = new ArrayList<>();
          for(AbstractPartyCharacteristicRequest ach : individualTMF632.getPartyCharacteristic()){
              if("avatarPicture".equals(ach.getName())){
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
                       ConsentArrayCharacteristicsDomain consent = new ConsentArrayCharacteristicsDomain();
                       consent.setName(ach.getName());
                       consent.setType(ach.getType());
                       consent.setValueType(ach.getValueType());
                       consent.setValue(buildListConsents(((ObjectArrayCharacteristic)ach).getValue()));
                       partyCharacteristics.add(consent);
                }
                if("contacts".equals(ach.getName())){
                       ContactArrayCharacteristicsDomain contact = new ContactArrayCharacteristicsDomain();
                       contact.setName(ach.getName());
                       contact.setType(ach.getType());
                       contact.setValueType(ach.getValueType());
                       contact.setValue(buildListContacts(((ObjectArrayCharacteristic)ach).getValue()));
                       partyCharacteristics.add(contact);
                }
              }
        return partyCharacteristics;
    }


}
