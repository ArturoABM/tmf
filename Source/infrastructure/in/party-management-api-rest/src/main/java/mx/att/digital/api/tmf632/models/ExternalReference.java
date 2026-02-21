package mx.att.digital.api.tmf632.models;

/**
 * Represents an external reference to a party entity in another system.
 * Contains information to identify and link to external identifiers.
 */
public class ExternalReference {
  private String externalIdentifierType;
  private String id;
  private String owner;

  public String getExternalIdentifierType() { return externalIdentifierType; }
  public void setExternalIdentifierType(String externalIdentifierType)
  { this.externalIdentifierType = externalIdentifierType; }
  public String getId() { return id; }
  public void setId(String id) { this.id = id; }
  public String getOwner() { return owner; }
  public void setOwner(String owner) { this.owner = owner; }
}
