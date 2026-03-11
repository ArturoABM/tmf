package mx.att.digital.api.tmf632.models.util;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.AddressUserConnector;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentDomain;
import mx.att.digital.api.tmf632.models.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactDomain;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.ContactUserConnector;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.MediumCharacteristicDomain;
import mx.att.digital.api.tmf632.models.PartialErrorDomain;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.ValidForDomain;

/**
 * IndividualUtil for tansform models
 */
public class IndividualUtil {

     /** 
      * buildIndividualDomain method
      * 
      * @param userSCIM2 usuarioSCIM2
      * @param userConnector usuario userConnector
      * @return IndividualNewDomain
      */
     public IndividualNewDomain buildIndividualDomain(UserSCIM2 userSCIM2, UserConnector userConnector, List<PartialErrorDomain> lstErrors){
          IndividualNewDomain individual = new IndividualNewDomain();

           individual.setHref("/partyManagement/v5/individual/"+ userSCIM2.getUserId());
           individual.setSchemaLocation("https://schemas.company.com/tmf632/Individual");
           individual.setType("Individual");
           individual.setBaseType("Party");
           individual.setId(userSCIM2.getUserId());
           individual.setGivenName(userSCIM2.getFirstName());          
           individual.setFamilyName(userSCIM2.getLastName());
           individual.setFullName(userSCIM2.getFirstName() + " " + userSCIM2.getLastName());

           if(userConnector == null){
            PartialErrorDomain error = new PartialErrorDomain();
               error.setCode("02");
               error.setMessage("User does not exist or is inactive in extended DB");
               if(lstErrors == null){
                  lstErrors = new ArrayList<>();
               }
               lstErrors.add(error);
             
           } else{
              if(userConnector.getProfile() != null){
                  if(userConnector.getProfile().getBirthDate() != null){
                    individual.setBirthDate(userConnector.getProfile().getBirthDate());
                  }

                  if(userConnector.getProfile().getAlias() != null){
                    individual.setPreferredGivenName(userConnector.getProfile().getAlias());
                  }
              }
           
              individual.setContactMedium(buildListContactMediumDomain(userConnector));
              individual.setPartyCharacteristic(buildPartyCharacteristic(userConnector, userSCIM2));
            }
           if(lstErrors != null && !lstErrors.isEmpty()){
            individual.setPartialErrors(lstErrors);
           }

          return individual;
  }


  /** 
   * @param userConnector
   * @return List<ContactMediumDomain>
   */
  private List<ContactMediumDomain> buildListContactMediumDomain(UserConnector userConnector) {
          List<ContactMediumDomain> contactMedium = new ArrayList<>();
          if(userConnector != null){
            ContactMediumDomain contactMed;
            ValidForDomain validFor;
            MediumCharacteristicDomain mediumCharacteristic;

            if (userConnector.getMsisdn() != null && !userConnector.getMsisdn().isBlank()) {
                contactMed = new ContactMediumDomain();
                contactMed.setType("PhoneContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerPhone");
                contactMed.setPhoneNumber(userConnector.getMsisdn());
                contactMedium.add(contactMed);
            }

            if (userConnector.getEmail()!= null && !userConnector.getEmail().isBlank()) {
                contactMed = new ContactMediumDomain();
                contactMed.setType("EmailContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerEmail");
                contactMed.setEmailAddress(userConnector.getEmail());
                contactMedium.add(contactMed);
            }

            if (userConnector.getAddresses() != null) {
                for (AddressUserConnector address : userConnector.getAddresses()) {
                    contactMed = new ContactMediumDomain();
                    contactMed.setType("GeographicAddressContactMedium");
                    contactMed.setId(address.getAddressId());
                    contactMed.setPreferred(true);
                    contactMed.setMediumType("addressList");
                    validFor = new ValidForDomain();
                    validFor.setEndDateTime(address.getCreatedAt().substring(0, 19)+"Z");
                    contactMed.setValidFor(validFor);
                    contactMed.setCity(address.getState());
                    contactMed.setPostCode(address.getPostalCode());
                    contactMed.setStreet1(address.getStreetAndNumber());
                    mediumCharacteristic = new MediumCharacteristicDomain();
                    mediumCharacteristic.setType("GeographicAddressMX");
                    mediumCharacteristic.setNeighborhood(address.getNeighborhood());
                    mediumCharacteristic.setMunicipality(address.getMunicipality());
                    mediumCharacteristic.setReference(address.getReference());
                    contactMed.setMediumCharacteristic(mediumCharacteristic);
                    contactMedium.add(contactMed);
                }
            }
          }
            return contactMedium;
    }
  
  /** 
   * @param userConnector
   * @param urlPhoto
   * @return List<AbstractCharacteristicDomain>
   */
  private List<AbstractCharacteristicDomain> buildPartyCharacteristic(UserConnector userConnector, UserSCIM2 userSCIM2){
          List<AbstractCharacteristicDomain> partyCharacteristics = new ArrayList<>();

          if(userSCIM2.getUrlPhoto() != null){
             StringCharacteristicDomain strAvatar = new StringCharacteristicDomain();
             strAvatar.setType("StringCharacteristic");
             strAvatar.setValueType("string");
             strAvatar.setName("avatarPicture");
             strAvatar.setValue(userSCIM2.getUrlPhoto());
             partyCharacteristics.add(strAvatar);
          }

          if(userSCIM2.getPassword() != null){
             StringCharacteristicDomain strPwd = new StringCharacteristicDomain();
             strPwd.setType("StringCharacteristic");
             strPwd.setValueType("string");
             strPwd.setName("password");
             strPwd.setValue(userSCIM2.getPassword());
             partyCharacteristics.add(strPwd);
          }

          if(userSCIM2.getUserName() != null){
             StringCharacteristicDomain userName = new StringCharacteristicDomain();
             userName.setType("StringCharacteristic");
             userName.setValueType("string");
             userName.setName("userName");
             userName.setValue(userSCIM2.getUserName());
             partyCharacteristics.add(userName);
          }

          if(userConnector != null){
            ConsentDomain consent;
            ContactDomain contact;

            if(userConnector.getInterestedTAGs() != null){
              StringArrayCharacteristicDomain strCh = new StringArrayCharacteristicDomain();
              strCh.setType("StringArrayCharacteristic");
              strCh.setValueType("array");
              strCh.setName("interestingItem");
              strCh.setValue(userConnector.getInterestedTAGs());
              partyCharacteristics.add(strCh);
            }

            if(userConnector.getConsents() != null){
              ConsentArrayCharacteristicsDomain consentCh = new ConsentArrayCharacteristicsDomain();
              consentCh.setType("ObjectArrayCharacteristic");
              consentCh.setValueType("array");
              consentCh.setName("consents");
              List<ConsentDomain> consentValues = new ArrayList<>();
              for(ConsentUserConnector item: userConnector.getConsents()){
                  consent =  new ConsentDomain();
                  consent.setConsentId(item.getConsentId());
                  consent.setConsentType(item.getConsentType());
                  consent.setStatus(item.getStatus());
                  consent.setCreatedAt(item.getCreatedAt().substring(0, 19)+"Z");
                  consent.setUpdatedAt(item.getUpdatedAt().substring(0, 19)+"Z");
                  consentValues.add(consent);
              }
              consentCh.setValue(consentValues);
              partyCharacteristics.add(consentCh);
            }

            if(userConnector.getContacts() != null){
              ContactArrayCharacteristicsDomain contactCh = new ContactArrayCharacteristicsDomain();
              contactCh.setType("ObjectArrayCharacteristic");
              contactCh.setValueType("array");
              contactCh.setName("contacts");
              List<ContactDomain> contactValues = new ArrayList<>();
              for(ContactUserConnector item: userConnector.getContacts()){
                  contact =  new ContactDomain();
                  contact.setAlias(item.getAlias());
                  contact.setContactId(item.getContactId());
                  contact.setContactPhone(item.getContactPhone());
                  contact.setCreatedAt(item.getCreatedAt().substring(0, 19)+"Z");
                  contact.setIsActive(item.getIsActive());
                  contact.setUpdatedAt(item.getUpdatedAt().substring(0, 19)+"Z");
                  contactValues.add(contact);
              }
              contactCh.setValue(contactValues);
              partyCharacteristics.add(contactCh);
            }
          }
        return partyCharacteristics;
    }

}
