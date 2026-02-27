package mx.att.digital.api.tmf632.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;




/**
 * Represents an individual party in the TMF632 Party Management API.
 * An individual is a single human being (a party characterized as a person).
 * This model follows the TMF632 specification for individual party representation.
 */
@Data
public class IndividualNewDomain {
    private String id;
    @JsonProperty("@type") 
    private String type;
    @JsonProperty("@baseType") 
    private String baseType;
    @JsonProperty("@schemaLocation") 
    private String schemaLocation;
    private String href;
    private String name;
    private String status;
    private String birthDate;
    private String givenName;
    private String preferredGivenName;
    private String familyName;
    private String fullName;
    private String gender;
    private List<AbstractCharacteristicDomain> partyCharacteristic;
    private List<ContactMediumDomain> contactMedium;
    private List<PartialErrorDomain> partialErrors;

}