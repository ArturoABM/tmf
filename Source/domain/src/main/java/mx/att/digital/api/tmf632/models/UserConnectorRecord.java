package mx.att.digital.api.tmf632.models;

import java.util.List;

/**
 * The type User connector record.
 */
public class UserConnectorRecord {

    /**
     * The type User connector get response.
     */
    public record UserConnectorGetResponse(
               UserConnector user    
        ){}

    /**
     * The type User connector delete response.
     */
    public record UserConnectorDeleteResponse(
                UserConnectorDelete user
        ){}

    /**
     * The type User connector.
     */
    public record UserConnector(
                String userId,
                String msisdn,
                String email,
                Boolean isPasswordTMP,
                List<String> interestedTAGs,
                Boolean verifiedEmail,
                Boolean isActive,
                String createdAt,
                String updatedAt,
                List<AddressUserConnector> addresses,
                List<ConsentUserConnector> consents,
                List<ContactUserConnector> contacts

        ){}

    /**
     * The type Address user connector.
     */
    public record AddressUserConnector(
                String addressId,
                String postalCode,
                String neighborhood,
                String state,
                String municipality,
                String streetAndNumber,
                String reference,
                Boolean isActive,
                String createdAt,
                String updatedAt
        ){}

    /**
     * The type Consent user connector.
     */
    public record ConsentUserConnector(

                String consentId,
                String consentType,
                String status,
                String createdAt,
                String updatedAt

        ){}

    /**
     * The type Contact user connector.
     */
    public record ContactUserConnector(

                String contactId,
                String alias,
                String contactPhone,
                Boolean isActive,
                String createdAt,
                String updatedAt

        ){}

    /**
     * The type User connector delete.
     */
    public record UserConnectorDelete(
               String code,
               String message,
               String customerId 
        ){}

}
