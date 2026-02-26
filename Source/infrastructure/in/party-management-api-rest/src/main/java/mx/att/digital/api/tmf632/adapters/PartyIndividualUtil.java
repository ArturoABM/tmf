package mx.att.digital.api.tmf632.adapters;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.AbstractPartyCharacteristicRequest;
import mx.att.digital.api.tmf632.models.Consent;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristic;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentDomain;
import mx.att.digital.api.tmf632.models.Contact;
import mx.att.digital.api.tmf632.models.ContactDomain;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristic;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactMedium;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.IndividualTMF632;
import mx.att.digital.api.tmf632.models.MediumCharacteristic;
import mx.att.digital.api.tmf632.models.StringCharacteristic;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristic;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ValidFor;


/**
 * UtilAdapter for transforming domain models into TMF632 API response IndividualDto.
 * **/
public class PartyIndividualUtil {

    private static final String SCHEMA = "https://schemas.company.com/tmf632/Individual";
    private final IndividualNewDomain individualDomain;

    public PartyIndividualUtil(IndividualNewDomain individualDomain) {
        this.individualDomain = individualDomain;
    }


    public IndividualTMF632 individualNewDomainToIndividualRequest(){
            
           IndividualTMF632 individualTMF632 = new IndividualTMF632();
           individualTMF632.setId(individualDomain.getId());
           individualTMF632.setHref("/partyManagement/v5/individual/"+individualDomain.getId());
           individualTMF632.setSchemaLocation(SCHEMA);
           individualTMF632.setType("Individual");
           individualTMF632.setBaseType("Party");
           individualTMF632.setBirthDate(individualDomain.getBirthDate());
           individualTMF632.setGivenName(individualDomain.getGivenName());
           individualTMF632.setPreferredGivenName(individualDomain.getPreferredGivenName());
           individualTMF632.setFamilyName(individualDomain.getFamilyName());
           individualTMF632.setFullName(individualDomain.getFullName());
           individualTMF632.setStatus(individualDomain.getStatus());
           if(individualDomain.getPartyCharacteristic() != null){
              individualTMF632.setPartyCharacteristic(buildPartyCharacteristicRequest());
           }
           if(individualDomain.getContactMedium() != null){
              individualTMF632.setContactMedium(buildContactMediumRequest());
           }

           return individualTMF632;
    }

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

    private List<AbstractPartyCharacteristicRequest> buildPartyCharacteristicRequest(){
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
              if(characteristic!=null)
                 partyCharacteristics.add((AbstractPartyCharacteristicRequest)characteristic);
        return partyCharacteristics;
    }

    /** 
     * @param userConnector
     * @return List<ContactMedium>
     */
    private List<ContactMedium> buildContactMediumRequest() {
      List<ContactMedium> contactMedium = new ArrayList<>();
      ContactMedium contactMed;
      ValidFor validFor;
      MediumCharacteristic mediumCharacteristic;
      
      for(ContactMediumDomain cmd : individualDomain.getContactMedium()){
            contactMed = new ContactMedium();
            contactMed.setId(cmd.getId());
            contactMed.setType(cmd.getType());
            contactMed.setPreferred(cmd.getPreferred());
            contactMed.setMediumType(cmd.getMediumType());
            contactMed.setPhoneNumber(cmd.getPhoneNumber());
            contactMed.setEmailAddress(cmd.getEmailAddress());
            if(cmd.getValidFor() != null){
              validFor = new ValidFor();
              validFor.setStartDateTime(cmd.getValidFor().getStartDateTime()); 
              validFor.setEndtDateTime(cmd.getValidFor().getEndtDateTime());  
              contactMed.setValidFor(validFor);
            }
            contactMed.setCity(cmd.getCity());
            contactMed.setPostCode(cmd.getPostCode());
            contactMed.setStreet1(cmd.getStreet1());
            
            if(cmd.getMediumCharacteristic() != null){
                mediumCharacteristic = new MediumCharacteristic();
                mediumCharacteristic.setType(cmd.getMediumCharacteristic().getType());
                mediumCharacteristic.setReference(cmd.getMediumCharacteristic().getReference());
                mediumCharacteristic.setNeighborhood(cmd.getMediumCharacteristic().getNeighborhood());
                mediumCharacteristic.setMunicipality(cmd.getMediumCharacteristic().getMunicipality());
                contactMed.setMediumCharacteristic(mediumCharacteristic);
            }
            contactMedium.add(contactMed);
        }
        return contactMedium;
  }

}
