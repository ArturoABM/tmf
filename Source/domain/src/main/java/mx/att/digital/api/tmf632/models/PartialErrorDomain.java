package mx.att.digital.api.tmf632.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartialErrorDomain {

    private String path;
    private String code;
    private String message;

}
