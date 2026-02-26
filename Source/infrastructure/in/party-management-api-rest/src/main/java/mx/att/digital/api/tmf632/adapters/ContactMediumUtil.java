package mx.att.digital.api.tmf632.adapters;

import mx.att.digital.api.tmf632.models.*;

import java.util.ArrayList;
import java.util.List;

/**
 * The type Contact medium util.
 */
public class ContactMediumUtil {

    /**
     * Build contact medium request list.
     *
     * @param individualDomain the individual domain
     * @return List<ContactMedium> list
     */
    public List<ContactMedium> buildContactMediumRequest(IndividualNewDomain individualDomain) {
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
