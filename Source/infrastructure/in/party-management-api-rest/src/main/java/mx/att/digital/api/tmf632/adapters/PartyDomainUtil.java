package mx.att.digital.api.tmf632.adapters;

import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import mx.att.digital.api.tmf632.models.ContactMedium;
import mx.att.digital.api.tmf632.models.ContactMediumDomain;
import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.IndividualTMF632;
import mx.att.digital.api.tmf632.models.MediumCharacteristicDomain;
import mx.att.digital.api.tmf632.models.ValidForDomain;


/**
 * The type Party domain util.
 */
@Slf4j
public class PartyDomainUtil {


    private IndividualTMF632 individualTMF632;


    /**
     * Constructor
     *
     * @param individualTMF632 the individual tmf 632
     */
    public PartyDomainUtil(IndividualTMF632 individualTMF632) {
        this.individualTMF632 = individualTMF632;
    }

    /**
     * Individual req to individual new domain individual new domain.
     *
     * @return the individual new domain
     */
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
              TMF632CharacteristicsUtil util = new TMF632CharacteristicsUtil();
              individualDomain.setPartyCharacteristic(util.buildPartyCharacteristicRequest(individualTMF632));
           }
           if(individualTMF632.getContactMedium() != null){
              individualDomain.setContactMedium(buildContactMediumDomain());
           }
          
           return individualDomain;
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




}
