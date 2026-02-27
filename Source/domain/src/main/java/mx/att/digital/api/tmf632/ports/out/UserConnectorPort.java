package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.UserConnector;
import mx.att.digital.api.tmf632.models.UserConnectorRequest;
import mx.att.digital.api.tmf632.models.UserConnectorResponse;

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
    UserConnector retrieveUserById(String id);


    /**
     * Update user by id user connector.
     *
     * @param id      the id
     * @param request the user to add
     * @return the user connector update response
     */
    UserConnectorResponse updateUser(String id, UserConnectorRequest request);

    /**
     * Update conset by id user connector.
     *
     * @param id           the id
     * @param idResource   the id resource
     * @param typeResource the type resource
     * @param request      the user to add
     * @return the user connector update response
     */
    UserConnectorResponse updateResource(String id, String idResource, String typeResource, 
                                                        UserConnectorRequest request);

    /**
     * Create user by id user connector.
     *
     * @param request the user to add
     * @return the user connector create response
     */
    UserConnectorResponse createUser(UserConnectorRequest request);

    /**
     * Delete user by id user connector delete response.
     *
     * @param id the id
     * @return the user connector delete response
     */
    UserConnectorResponse deleteUser(String id);

    /**
     * DeleteUserResourceById user by id user connector delete response.
     *
     * @param id           the id user
     * @param idResource   the id resource  to delete
     * @param typeResource the type resource to delete
     * @return the user connector delete response
     */
    UserConnectorResponse deleteResource(String id, String idResource, String typeResource);

}
