package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;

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
    UserCIM2 retrieveUserInfoByName(String userName);

    /**
     * Retrieve user info by id user cim 2.
     *
     * @param id the id
     * @return the user cim 2
     */
    UserCIM2 retrieveUserInfoById(String id);

    /**
     * Delete user by id user delete cim 2.
     *
     * @param id the id
     * @return the user delete cim 2
     */
    UserDeleteCIM2 deleteUserById(String id);

}

