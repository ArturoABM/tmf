package mx.att.digital.api.tmf632.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserConnector {

    private String userId;
    private String msisdn;
    private String email;
    private Boolean isPasswordTMP;
    private List<String> interestedTAGs;
    private Boolean verifiedEmail;
    private ProfileUserConnector profile;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;
    private List<AddressUserConnector> addresses;
    private List<ConsentUserConnector> consents;
    private List<ContactUserConnector> contacts;

}
