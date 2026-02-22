package mx.att.digital.api.tmf632.models;

/**
 * The type Custom scim 2 record.
 */
public class CustomSCIM2Record {

    /**
     * The type Custom scim 2 get response.
     */
    public record CustomSCIM2GetResponse(
           UserCIM2 user
    ){}

    /**
     * The type User cim 2.
     */
    public record UserCIM2(

        String userId,
        String userName,
        String firstName,
        String lastName,
        String email,
        String phone,
        String consent,
        String urlPhoto,
        String numberConsents,
        String isAdmin

    ){}

    /**
     * The type Custom scim 2 del response.
     */
    public record CustomSCIM2DelResponse(
           UserDeleteCIM2 user
    ){}

    /**
     * The type User delete cim 2.
     */
    public record UserDeleteCIM2(

         String  userId,
         Boolean deleted

    ){}

}
