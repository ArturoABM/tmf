package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

/**
 * The Class PartyDomain.
 */
@Data

/**
 * The Class PartyDomainBuilder.
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndividualDomain {

	/** The party type. */
	@NotNull
	  private String gender;
	@NotNull
	  private String placeOfBirth;
	@NotNull
	  private String countryOfBirth;
	@NotNull
	  private String nationality;
	@NotNull
	  private String maritalStatus;
	@NotNull
	private @Nullable IndividualStateTypeDomain status;
}
