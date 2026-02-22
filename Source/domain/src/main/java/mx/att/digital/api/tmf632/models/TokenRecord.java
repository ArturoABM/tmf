package mx.att.digital.api.tmf632.models;

/**
 * The type Token record.
 */
public class TokenRecord {

    /**
     * The type Token.
     */
    public record Token(
           String access_token,
           String scope,
           String token_type,
           String expires_in
    ){} 
    
}
