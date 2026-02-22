package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Enumeration of valid state types for an individual in the TMF632 domain model.
 * Represents the lifecycle states that an individual party can have.
 */
public enum IndividualStateTypeDomain {

    /**
     * Individual has been initialized but not yet validated
     */
    INITIALIZED("initialized"),

    /**
     * Individual has been validated and confirmed
     */
    VALIDATED("validated"),

    /**
     * Individual is marked as deceased
     */
    DECEASED("deceased");

	  private final String value;

	  IndividualStateTypeDomain(String value) {
	    this.value = value;
	  }

    /**
     * Gets the string value of this state type.
     *
     * @return the state value as a string
     */
    @JsonValue
	  public String getValue() {
	    return value;
	  }

    /**
     * To string string.
     *
     * @return the string
     */
    @Override
	  public String toString() {
	    return String.valueOf(value);
	  }

    /**
     * Creates an IndividualStateTypeDomain from its string value.
     *
     * @param value the string value to convert
     * @return the corresponding IndividualStateTypeDomain enum value
     * @throws IllegalArgumentException if the value does not match any enum constant
     */
    @JsonCreator
	  public static IndividualStateTypeDomain fromValue(String value) {
	    for (IndividualStateTypeDomain b : IndividualStateTypeDomain.values()) {
	      if (b.value.equals(value)) {
	        return b;
	      }
	    }
	    throw new IllegalArgumentException("Unexpected value '" + value + "'");
	  }
}
