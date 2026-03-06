package mx.att.digital.api.tmf632.models;

import java.util.List;

import lombok.Data;

@Data
public class TMF629CustomResponse {

    private String baseType;
    private String schemaLocation;
    private String href;
    private String id;
    private String name;
    private String description;
    private String role;
    private TMF629EngagedParty engagedParty;
    private String partyRoleSpecification;
    private List<TMF629Characteristic> characteristic;
    private List<String> account;
    private List<String> agreement;
    private List<TMF629ContactMedium> contactMedium;
    private List<String> paymentMethod;
    private List<String> creditProfile;
    private List<String> relatedParty;
    private String status;
    private String statusReason;
    private ValidForDomain validFor;


    public record TMF629EngagedParty(
        String type,
        String baseType,
        String schemaLocation,
        String href,
        String id,
        String name,
        String referredType
    ){}

    public record TMF629Characteristic(
        String type,
        String baseType,
        String schemaLocation,
        String id,
        String name,
        String valueType,
        List<String> characteristicRelationship
    ){}

    public record TMF629ContactMedium(
        String type,
        String baseType,
        String schemaLocation,
        String id,
        String preferred,
        String contactType,
        ValidForDomain validFor,
        String phoneNumber
    ){}

}
