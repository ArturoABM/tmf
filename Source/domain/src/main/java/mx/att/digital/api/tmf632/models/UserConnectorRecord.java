package mx.att.digital.api.tmf632.models;

import java.util.List;

public class UserConnectorRecord {

        public record UserConnectorGetResponse(
               UserConnector user    
        ){}

        public record UserConnectorDeleteResponse(
                UserConnectorDelete user
        ){}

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

        public record ConsentUserConnector(

                String consentId,
                String consentType,
                String status,
                String createdAt,
                String updatedAt

        ){}

        public record ContactUserConnector(

                String contactId,
                String alias,
                String contactPhone,
                Boolean isActive,
                String createdAt,
                String updatedAt

        ){}

        public record UserConnectorDelete(
               String code,
               String message,
               String customerId 
        ){}

}
