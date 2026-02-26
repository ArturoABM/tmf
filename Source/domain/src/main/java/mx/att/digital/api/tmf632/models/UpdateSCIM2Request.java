package mx.att.digital.api.tmf632.models;

import lombok.Data;

@Data
public class UpdateSCIM2Request {

    private Reference reference;
    private UserSCIM2 user;

}
