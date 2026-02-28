package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomCIAMAddUserRequest;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.CustomSCIM2GetResponse;
import mx.att.digital.api.tmf632.models.UserSCIM2;
import mx.att.digital.api.tmf632.models.UserSCIM2Delete;

/**
 * The interface Custom scim 2 connector port.
 */
public interface CustomSCIM2ConnectorPort {

    /**
     * Retrieve user info by name user cim 2.
     *
     * @param userName the user name
     * @return the user cim 2
     */
    UserSCIM2 retrieveUserInfoByName(String userName);

    /**
     * Retrieve user info by id user cim 2.
     *
     * @param id the id
     * @return the user cim 2
     */
    UserSCIM2 retrieveUserInfoById(String id);

    /**
     * Delete user by id user delete cim 2.
     *
     * @param id the id
     * @return the user delete cim 2
     */
    UserSCIM2Delete deleteUserById(String id);

     /**
     * Update user by id for cim 2.
     *
     * @param id the id
     * @param user the user to update
     * @return the user update cim 2
     */
    UserSCIM2 updateUserById(String id, UserSCIM2 user);

    /**
     * Add User CIM
     * @param request user data to add
     * @return CustomSCIM2GetResponse user adde
     */
    CustomSCIM2GetResponse addUser(CustomCIAMAddUserRequest request);

}

