package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.IndividualNewDomain;
import mx.att.digital.api.tmf632.models.IndividualTMF632;


/**
 * UtilAdapter for transforming domain models into TMF632 API response IndividualDto.
 */
public class PartyIndividualUtil {

    private static final String SCHEMA = "https://schemas.company.com/tmf632/Individual";
    private final IndividualNewDomain individualDomain;

    /**
     * Instantiates a new Party individual util.
     *
     * @param individualDomain the individual domain
     */
    public PartyIndividualUtil(IndividualNewDomain individualDomain) {
        this.individualDomain = individualDomain;
    }


    /**
     * Individual new domain to individual request individual tmf 632.
     *
     * @return the individual tmf 632
     */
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
              CharacteristicsUtil utilch = new CharacteristicsUtil();
              individualTMF632.setPartyCharacteristic(utilch.buildPartyCharacteristicRequest(individualDomain));
           }
           if(individualDomain.getContactMedium() != null){
              ContactMediumUtil cmUtil = new ContactMediumUtil();
              individualTMF632.setContactMedium(cmUtil.buildContactMediumRequest(individualDomain));
           }

           return individualTMF632;
    }



}
