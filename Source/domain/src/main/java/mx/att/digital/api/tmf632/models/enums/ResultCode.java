package mx.att.digital.api.tmf632.models.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * The Enum ResultCode.
 */
@AllArgsConstructor
@Getter
public enum ResultCode {
	
	/*
	 * INITIALIZED("initialized"),
	  
	  VALIDATED("validated"),
	  
	  DECEASED("deceased");
	 * */

    /**
     * The successful.
     */
    SUCCESSFUL(0, "Exitoso"),

    /**
     * Initialized result code.
     */
    INITIALIZED(5, "Otros"),

    /**
     * Validated result code.
     */
    VALIDATED(13, "Validado"),

    /**
     * Deceased result code.
     */
    DECEASED(30, "Falló");

    /** The code. */
    private final int code;
    
    /** The message. */
    private final String message;

    /**
     * From code.
     *
     * @param code the code
     * @return the result code
     */
    public static ResultCode fromCode(int code) {
        for (ResultCode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown code: " + code);
    }

    /**
     * From message.
     *
     * @param message the message
     * @return the result code
     */
    public static ResultCode fromMessage(String message) {
        for (ResultCode value : values()) {
            if (value.message.equalsIgnoreCase(message)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown message: " + message);
    }

}