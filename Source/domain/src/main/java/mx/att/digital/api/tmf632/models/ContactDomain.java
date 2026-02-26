package mx.att.digital.api.tmf632.models;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Contact domain.
 */
@Getter
@Setter
public class ContactDomain {

    private String contactId;
    private String alias;
    private String contactPhone;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;

}
