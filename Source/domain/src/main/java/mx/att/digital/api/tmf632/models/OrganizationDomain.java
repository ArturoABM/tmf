package mx.att.digital.api.tmf632.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model representing an organization party in the business layer.
 * Contains core organization attributes used for business logic processing.
 * This is the domain representation used internally, separate from API DTOs.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationDomain {
  private String id;
  private String type;      // "@type"
  private String baseType;  // "@baseType"
  private String name;
  private String status;
  private boolean isLegalEntity;
}
