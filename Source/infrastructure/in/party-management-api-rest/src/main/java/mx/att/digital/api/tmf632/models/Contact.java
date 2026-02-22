package mx.att.digital.api.tmf632.models;

import lombok.Getter;
import lombok.Setter;

/**
 * The type Contact.
 */
@Getter
@Setter
public class Contact {

    private String contactId;
    private String alias;
    private String contactPhone;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;

}
