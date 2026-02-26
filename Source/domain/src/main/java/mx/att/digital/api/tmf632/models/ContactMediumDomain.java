package mx.att.digital.api.tmf632.models;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Contact medium.
 */
@Getter
@Setter
public class ContactMediumDomain {

       private String id;
       private String type;
       private Boolean preferred;
       private String mediumType;
       private String phoneNumber;
       private String emailAddress;
       private ValidForDomain validFor;
       private String city;
       private String postCode;
       private String street1;
       private MediumCharacteristicDomain mediumCharacteristic;


}
