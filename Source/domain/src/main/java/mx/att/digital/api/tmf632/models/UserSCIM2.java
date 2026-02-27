package mx.att.digital.api.tmf632.models;

import lombok.Data;

/**
 * The type User scim 2.
 */
@Data
public class UserSCIM2 {

    private String userId;
    private String password;
    private String userName;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String consent;
    private String urlPhoto;
    private String numberConsents;
    private String isAdmin;

}
