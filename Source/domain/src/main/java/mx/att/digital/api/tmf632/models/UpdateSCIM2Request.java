package mx.att.digital.api.tmf632.models;

import lombok.Data;

/**
 * The type Update scim 2 request.
 */
@Data
public class UpdateSCIM2Request {

    private Reference reference;
    private UserSCIM2 user;

}
