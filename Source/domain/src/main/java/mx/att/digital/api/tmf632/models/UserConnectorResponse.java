package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserConnectorResponse {

    private String codigo;
    private String mensaje;
    private String userId;

}
