package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum IndividualStateTypeDomain {
	  
	  INITIALIZED("initialized"),
	  
	  VALIDATED("validated"),
	  
	  DECEASED("deceased");

	  private final String value;

	  IndividualStateTypeDomain(String value) {
	    this.value = value;
	  }

	  @JsonValue
	  public String getValue() {
	    return value;
	  }

	  @Override
	  public String toString() {
	    return String.valueOf(value);
	  }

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
