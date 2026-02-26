package mx.att.digital.api.tmf632.models.util;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import mx.att.digital.api.tmf632.models.AbstractCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ConsentArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ConsentDomain;
import mx.att.digital.api.tmf632.models.ContactArrayCharacteristicsDomain;
import mx.att.digital.api.tmf632.models.ContactDomain;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.MediumCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringArrayCharacteristicDomain;
import mx.att.digital.api.tmf632.models.StringCharacteristicDomain;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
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
     public IndividualNewDomain buildIndividualDomain(UserSCIM2 userSCIM2, UserConnector userConnector){
          IndividualNewDomain individual = new IndividualNewDomain();

           individual.setHref("/partyManagement/v5/individual/"+ userSCIM2.getUserId());
           individual.setSchemaLocation("https://schemas.company.com/tmf632/Individual");
           individual.setType("Individual");
           individual.setBaseType("Party");
           individual.setId(userSCIM2.getUserId());
           individual.setGivenName(userSCIM2.getFirstName());
           // TODO revisar campo con ARQ [ciam.user.profileName]
           individual.setPreferredGivenName("PreferedName");
           individual.setFamilyName(userSCIM2.getLastName());
           individual.setFullName(userSCIM2.getFirstName() + " " + userSCIM2.getLastName());
            // TODO revisar campo con ARQ [ciam.accountStatus]
           if(userConnector != null){
              individual.setStatus(userConnector.isActive() ? "active":"inactive");
           } else{
               individual.setStatus("active");
           }
             //TODO no viene el atributo en la respuesta de UserConnector
             // [user-connector.user.profile.birthDay]
             
           individual.setBirthDate(generarFechaAleatoria());
           individual.setContactMedium(buildListContactMediumDomain(userConnector));
           individual.setPartyCharacteristic(buildPartyCharacteristic(userConnector, userSCIM2.getUrlPhoto()));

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

            if (!userConnector.msisdn().isEmpty()) {
                contactMed = new ContactMediumDomain();
                contactMed.setType("PhoneContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerPhone");
                contactMed.setPhoneNumber(userConnector.msisdn());
                contactMedium.add(contactMed);
            }

            if (!userConnector.email().isEmpty()) {
                contactMed = new ContactMediumDomain();
                contactMed.setType("EmailContactMedium");
                contactMed.setPreferred(true);
                contactMed.setMediumType("registerEmail");
                contactMed.setEmailAddress(userConnector.email());
                contactMedium.add(contactMed);
            }

            if (userConnector.addresses() != null) {
                for (AddressUserConnector address : userConnector.addresses()) {
                    contactMed = new ContactMediumDomain();
                    contactMed.setType("GeographicAddressContactMedium");
                    contactMed.setId(address.addressId());
                    contactMed.setPreferred(true);
                    contactMed.setMediumType("addressList");
                    validFor = new ValidForDomain();
                    validFor.setEndtDateTime(address.createdAt().substring(0, 19)+"Z");
                    contactMed.setValidFor(validFor);
                    contactMed.setCity(address.state());
                    contactMed.setPostCode(address.postalCode());
                    contactMed.setStreet1(address.streetAndNumber());
                    mediumCharacteristic = new MediumCharacteristicDomain();
                    mediumCharacteristic.setType("GeographicAddressMX");
                    mediumCharacteristic.setNeighborhood(address.neighborhood());
                    mediumCharacteristic.setMunicipality(address.municipality());
                    mediumCharacteristic.setReference(address.reference());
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
  private List<AbstractCharacteristicDomain> buildPartyCharacteristic(UserConnector userConnector, String urlPhoto){
          List<AbstractCharacteristicDomain> partyCharacteristics = new ArrayList<>();

          if(urlPhoto != null){
             StringCharacteristicDomain strAvatar = new StringCharacteristicDomain();
             strAvatar.setType("StringCharacteristic");
             strAvatar.setValueType("string");
             strAvatar.setName("avatarPicture");
             strAvatar.setValue(urlPhoto);
             partyCharacteristics.add(strAvatar);
          }

          if(userConnector != null){
            ConsentDomain consent;
            ContactDomain contact;

            if(userConnector.interestedTAGs() != null){
              StringArrayCharacteristicDomain strCh = new StringArrayCharacteristicDomain();
              strCh.setType("StringArrayCharacteristic");
              strCh.setValueType("array");
              strCh.setName("interestingItem");
              strCh.setValue(userConnector.interestedTAGs());
              partyCharacteristics.add(strCh);
            }

            if(userConnector.consents() != null){
              ConsentArrayCharacteristicsDomain consentCh = new ConsentArrayCharacteristicsDomain();
              consentCh.setType("ObjectArrayCharacteristic");
              consentCh.setValueType("array");
              consentCh.setName("consents");
              List<ConsentDomain> consentValues = new ArrayList<>();
              for(ConsentUserConnector item: userConnector.consents()){
                  consent =  new ConsentDomain();
                  consent.setConsentId(item.consentId());
                  consent.setConsentType(item.consentType());
                  consent.setStatus(item.status());
                  consent.setCreatedAt(item.createdAt().substring(0, 19)+"Z");
                  consent.setUpdatedAt(item.updatedAt().substring(0, 19)+"Z");
                  consentValues.add(consent);
              }
              consentCh.setValue(consentValues);
              partyCharacteristics.add(consentCh);
            }

            if(userConnector.contacts() != null){
              ContactArrayCharacteristicsDomain contactCh = new ContactArrayCharacteristicsDomain();
              contactCh.setType("ObjectArrayCharacteristic");
              contactCh.setValueType("array");
              contactCh.setName("contacts");
              List<ContactDomain> contactValues = new ArrayList<>();
              for(ContactUserConnector item: userConnector.contacts()){
                  contact =  new ContactDomain();
                  contact.setAlias(item.alias());
                  contact.setContactId(item.contactId());
                  contact.setContactPhone(item.contactPhone());
                  contact.setCreatedAt(item.createdAt().substring(0, 19)+"Z");
                  contact.setIsActive(item.isActive());
                  contact.setUpdatedAt(item.updatedAt().substring(0, 19)+"Z");
                  contactValues.add(contact);
              }
              contactCh.setValue(contactValues);
              partyCharacteristics.add(contactCh);
            }
          }
        return partyCharacteristics;
    }

    private String generarFechaAleatoria() {
        Instant START = Instant.parse("1950-01-01T00:00:00Z");
        Instant END   = Instant.parse("2008-12-31T00:00:00Z");
        long startMillis = START.toEpochMilli();
        long endMillis   = END.toEpochMilli();
        
        long randomMillis = ThreadLocalRandom
                .current()
                .nextLong(startMillis, endMillis);

        return Instant.ofEpochMilli(randomMillis).toString();
    }

}
