package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;

/**
 * The interface User connector port.
 */
public interface UserConnectorPort {

    /**
     * Retrieve user by id user connector get response.
     *
     * @param id the id
     * @return the user connector get response
     */
    UserConnectorGetResponse retrieveUserById(String id);

    /**
     * Delete user by id user connector delete response.
     *
     * @param id the id
     * @return the user connector delete response
     */
    UserConnectorDeleteResponse deleteUserById(String id);

}
