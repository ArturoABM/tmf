package mx.att.digital.api.tmf632.adapters;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.Consent;
import mx.att.digital.api.tmf632.models.Contact;
import mx.att.digital.api.tmf632.models.ContactMedium;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;
import mx.att.digital.api.tmf632.models.IndividualNew;
import mx.att.digital.api.tmf632.models.MediumCharacteristic;
import mx.att.digital.api.tmf632.models.PartyCharacteristic;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.ValidFor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;


/**
 * Adapter for transforming domain models into TMF632 API response IndividualDto.
 * Handles enrichment with TMF-compliant metadata, schemas, external references, and business logic for
 * characteristic derivation.
 */
@Slf4j
@Component
public class PartyIndividualResponseAdapter {

    private static final String INDIVIDUAL_SCHEMA = "https://schemas.company.com/tmf632/Individual";
        /**
     * To individual dto individual new.
     *
     * @param userSCIM2     the user scim 2
     * @param userConnector the user connector
     * @return the individual new
     */
    public IndividualNew toIndividualDto(UserCIM2 userSCIM2, UserConnector userConnector) {
          IndividualNew dto = new IndividualNew();
          PartyCharacteristic characteristic;
          Consent consent;
          Contact contact;

          dto.setId(userSCIM2.userId());
          dto.setHref("/partyManagement/v5/individual/" + userSCIM2.userId());
          dto.setType("Individual");
          dto.setBaseType("Party");
          dto.setSchemaLocation(INDIVIDUAL_SCHEMA);
          //TODO validar con Mike Barroso - ciam.accountStatus
          dto.setStatus(userSCIM2.isAdmin());
        
          // TODO dto.setBirthDate(userConnector.);
          List<PartyCharacteristic> partyCharacteristics = new ArrayList<>();
          if(userConnector.interestedTAGs() != null){
             characteristic = new PartyCharacteristic();
             characteristic.setType("StringArrayCharacteristic");
             characteristic.setValueType("array");
             characteristic.setName("interestingItem");
             characteristic.setValue(userConnector.interestedTAGs());
             partyCharacteristics.add(characteristic);
          }

          if(userConnector.consents() != null){
             characteristic = new PartyCharacteristic();
             characteristic.setType("ObjectArrayCharacteristic");
             characteristic.setValueType("array");
             characteristic.setName("consents");
             List<Consent> consentValues = new ArrayList<>();
             for(ConsentUserConnector item: userConnector.consents()){
                 consent =  new Consent();
                 consent.setConsentId(item.consentId());
                 consent.setConsentType(item.consentType());
                 consent.setStatus(item.status());
                 consent.setCreatedAt(item.createdAt());
                 consent.setUpdatedAt(item.updatedAt());
                 consentValues.add(consent);
             }
             characteristic.setValue(consentValues);
             partyCharacteristics.add(characteristic);
          }

          if(userConnector.contacts() != null){
            characteristic = new PartyCharacteristic();
            characteristic.setType("ObjectArrayCharacteristic");
            characteristic.setValueType("array");
            characteristic.setName("contacts");
            List<Contact> contactValues = new ArrayList<>();
            for(ContactUserConnector item: userConnector.contacts()){
                contact =  new Contact();
                contact.setAlias(item.alias());
                contact.setContactId(item.contactId());
                contact.setContactPhone(item.contactPhone());
                contact.setCreatedAt(item.createdAt());
                contact.setIsActive(item.isActive());
                contact.setUpdatedAt(item.updatedAt());
                contactValues.add(contact);
            }
            characteristic.setValue(contactValues);
            partyCharacteristics.add(characteristic);
          }
          dto.setPartyCharacteristic(partyCharacteristics);
          dto.setContactMedium(buildListContactMedium(userConnector));

          return dto;
  }


    /**
     * Build list contact medium list.
     *
     * @param userConnector the user connector
     * @return the list
     */
    public  List<ContactMedium> buildListContactMedium( UserConnector userConnector) {
      List<ContactMedium> contactMedium = new ArrayList<>();
      ContactMedium contactMed;
      ValidFor validFor;
      MediumCharacteristic mediumCharacteristic;

      if (!userConnector.msisdn().isEmpty()) {
          contactMed = new ContactMedium();
          contactMed.setType("PhoneContactMedium");
          contactMed.setPreferred(true);
          contactMed.setMediumType("registerPhone");
          contactMed.setPhoneNumber(userConnector.msisdn());
          contactMedium.add(contactMed);
      }

      if (!userConnector.email().isEmpty()) {
          contactMed = new ContactMedium();
          contactMed.setType("EmailContactMedium");
          contactMed.setPreferred(true);
          contactMed.setMediumType("registerEmail");
          contactMed.setPhoneNumber(userConnector.email());
          contactMedium.add(contactMed);
      }

      if (userConnector.addresses() != null) {
          for (AddressUserConnector address : userConnector.addresses()) {
              contactMed = new ContactMedium();
              contactMed.setType("GeographicAddressContactMedium");
              contactMed.setId(address.addressId());
              contactMed.setPreferred(true);
              contactMed.setMediumType("addressList");
              validFor = new ValidFor();
              validFor.setEndtDateTime(address.createdAt());
              contactMed.setValidFor(validFor);
              contactMed.setCity(address.state());
              contactMed.setPostCode(address.postalCode());
              contactMed.setStreet1(address.streetAndNumber());
              mediumCharacteristic = new MediumCharacteristic();
              mediumCharacteristic.setType("GeographicAddressMX");
              mediumCharacteristic.setNeighborhood(address.neighborhood());
              mediumCharacteristic.setMunicipality(address.municipality());
              mediumCharacteristic.setReference(address.reference());
              contactMed.setMediumCharacteristic(mediumCharacteristic);
              contactMedium.add(contactMed);
          }
      }
      return contactMedium;
  }

    /**
     * To individual dto individual new.
     *
     * @param userSCIM2 the user scim 2
     * @return the individual new
     */
    public IndividualNew toIndividualDto(UserDeleteCIM2 userSCIM2) {
          IndividualNew dto = new IndividualNew();
          dto.setId(userSCIM2.userId());
          dto.setStatus("inacive");
          return dto;
   
        }
}
