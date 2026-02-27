package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsentUserConnector {

    private String consentId;
    private String consentType;
    private String status;
    private String createdAt;
    private String updatedAt;

}
