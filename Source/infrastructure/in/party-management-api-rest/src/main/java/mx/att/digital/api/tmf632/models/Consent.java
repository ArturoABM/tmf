package mx.att.digital.api.tmf632.models;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Consent.
 */
@Getter
@Setter
public class Consent {

    private String consentId;
    private String consentType;
    private String status;
    private String createdAt;
    private String updatedAt;

}
