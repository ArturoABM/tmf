package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressUserConnector {

    private String addressId;
    private String postalCode;
    private String neighborhood;
    private String state;
    private String municipality;
    private String streetAndNumber;
    private String reference;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;

}
