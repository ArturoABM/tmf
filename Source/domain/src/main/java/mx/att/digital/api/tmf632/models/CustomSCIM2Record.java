package mx.att.digital.api.tmf632.models;

public class CustomSCIM2Record {

    public record CustomSCIM2GetResponse(
           UserCIM2 user
    ){}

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
        String isAdmin,
        String password

    ){}

    public record CustomCIAMAddUserRequest(
        CIAMReference reference,
        UserCIM2 user
    ){}

    public record CIAMReference(
        String idad
    ){

    }

    public record CustomSCIM2DelResponse(
           UserDeleteCIM2 user
    ){}

    public record UserDeleteCIM2(

         String  userId,
         Boolean deleted

    ){}

}
