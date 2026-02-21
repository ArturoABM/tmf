package mx.att.digital.api.tmf632.ports.out;

import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserCIM2;
import mx.att.digital.api.tmf632.models.CustomSCIM2Record.UserDeleteCIM2;

public interface CustomSCIM2ConnectorPort {

    UserCIM2 retrieveUserInfoByName(String userName);

    UserCIM2 retrieveUserInfoById(String id);

    UserDeleteCIM2 deleteUserById(String id);

}

