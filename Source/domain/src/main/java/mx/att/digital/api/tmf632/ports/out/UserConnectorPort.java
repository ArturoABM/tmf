package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorDeleteResponse;
import mx.att.digital.api.tmf632.models.UserConnectorRecord.UserConnectorGetResponse;

public interface UserConnectorPort {

    UserConnectorGetResponse retrieveUserById(String id);

    UserConnectorDeleteResponse deleteUserById(String id);

}
