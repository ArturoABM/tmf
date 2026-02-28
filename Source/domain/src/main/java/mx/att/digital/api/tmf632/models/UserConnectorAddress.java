package mx.att.digital.api.tmf632.models;

import java.util.List;

/**
 * The type User connector record.
 */
public class UserConnectorAddress {

    /**
     * The type User connector get response.
     */
    public record UserConnectorAddressObj(
               UserConnectorAdd user    
        ){}

    /**
     * The type User connector.
     */
    public record UserConnectorAdd(
                String userId,
                List<AddressUserConnector> addresses
        ){}

    

}
