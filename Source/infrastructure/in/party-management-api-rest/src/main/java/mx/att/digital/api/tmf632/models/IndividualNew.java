package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * Represents an individual party in the TMF632 Party Management API.
 * An individual is a single human being (a party characterized as a person).
 * This model follows the TMF632 specification for individual party representation.
 */
@Getter
@Setter
public class IndividualNew {
    private String id;

    @JsonProperty("@type")
    private String type;

    @JsonProperty("@baseType")
    private String baseType;

    @JsonProperty("@schemaLocation")
    private String schemaLocation;

    @JsonProperty("href")
    private String href;

    private String name;
    private String status;

    //BM215D
    private String birthDate;
    private String givenName;
    private String preferredGivenName;
    private String familyName;
    private String fullName;

    private List<PartyCharacteristic> partyCharacteristic;
    private List<ContactMedium> contactMedium;

    }
