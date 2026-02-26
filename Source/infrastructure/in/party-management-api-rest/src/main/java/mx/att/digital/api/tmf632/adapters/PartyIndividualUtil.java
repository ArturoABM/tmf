package mx.att.digital.api.tmf632.adapters;

import java.util.ArrayList;
import java.util.List;

import mx.att.digital.api.tmf632.models.Consent;
import mx.att.digital.api.tmf632.models.Contact;
import mx.att.digital.api.tmf632.models.ContactMedium;
import mx.att.digital.api.tmf632.models.MediumCharacteristic;
import mx.att.digital.api.tmf632.models.PartyCharacteristic;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.AddressUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ConsentUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.ContactUserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnector;
import mx.att.digital.api.tmf632.models.ValidFor;


/**
 * UtilAdapter for transforming domain models into TMF632 API response IndividualDto.
 * **/
public class PartyIndividualUtil {

    private final UserConnector userConnector;

    /**
     * Constructor
     * @param userConnector
     * **/
    public PartyIndividualUtil(UserConnector userConnector) {
        this.userConnector = userConnector;
    }

    /** 
     * @param userConnector
     * @return List<ContactMedium>
     */
    public  List<ContactMedium> buildListContactMedium() {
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

   List<PartyCharacteristic> buildPartyCharacteristic(){
          List<PartyCharacteristic> partyCharacteristics = new ArrayList<>();
          PartyCharacteristic characteristic;
          Consent consent;
          Contact contact;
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
        return partyCharacteristics;
    }
}
