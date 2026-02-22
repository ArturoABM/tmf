package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Contact medium.
 */
@Getter
@Setter
public class ContactMedium {

       private String id;
       @JsonProperty("@type")
       private String type;
       private Boolean preferred;
       private String mediumType;
       private String phoneNumber;
       private String emailAddress;
       private ValidFor validFor;
       private String city;
       private String postCode;
       private String street1;
       private MediumCharacteristic mediumCharacteristic;


}

