package mx.att.digital.api.tmf632.models;

import java.util.List;

/**
 * The type User connector record.
 */
public class UserConnectorConsents {

    /**
     * The type User connector get response.
     */
    public record UserConnectorConsentsObj(
               UserConnectorCons user    
        ){}

    /**
     * The type User connector.
     */
    public record UserConnectorCons(
                String userId,
                
                List<ConsentUserConnector> consents
        ){}


}
