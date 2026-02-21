package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Represents an individual party in the TMF632 Party Management API.
 * An individual is a single human being (a party characterized as a person).
 * This model follows the TMF632 specification for individual party representation.
 */
public class Individual {
    private String id;

    @JsonProperty("@type")
    private String type;

    @JsonProperty("@baseType")
    private String baseType;

    @JsonProperty("@schemaLocation")
    private String schemaLocation;

    @JsonProperty("href")
    private String href;

    private String name;
    private String status;
    private List<Map<String, Object>> contactMedium;
    private List<Map<String, Object>> characteristic;
    private List<ExternalReference> externalReference;

    /**
     * Gets id.
     *
     * @return the id
     */
    public String getId() { return id; }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(String id) { this.id = id; }

    /**
     * Gets type.
     *
     * @return the type
     */
    public String getType() { return type; }

    /**
     * Sets type.
     *
     * @param type the type
     */
    public void setType(String type) { this.type = type; }

    /**
     * Gets base type.
     *
     * @return the base type
     */
    public String getBaseType() { return baseType; }

    /**
     * Sets base type.
     *
     * @param baseType the base type
     */
    public void setBaseType(String baseType) { this.baseType = baseType; }

    /**
     * Gets schema location.
     *
     * @return the schema location
     */
    public String getSchemaLocation() { return schemaLocation; }

    /**
     * Sets schema location.
     *
     * @param schemaLocation the schema location
     */
    public void setSchemaLocation(String schemaLocation) { this.schemaLocation = schemaLocation; }

    /**
     * Gets href.
     *
     * @return the href
     */
    public String getHref() { return href; }

    /**
     * Sets href.
     *
     * @param href the href
     */
    public void setHref(String href) { this.href = href; }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() { return name; }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) { this.name = name; }

    /**
     * Gets status.
     *
     * @return the status
     */
    public String getStatus() { return status; }

    /**
     * Sets status.
     *
     * @param status the status
     */
    public void setStatus(String status) { this.status = status; }

    /**
     * Gets contact medium.
     *
     * @return the contact medium
     */
    public List<Map<String, Object>> getContactMedium() { return contactMedium; }

    /**
     * Sets contact medium.
     *
     * @param contactMedium the contact medium
     */
    public void setContactMedium(List<Map<String, Object>> contactMedium) { this.contactMedium = contactMedium; }

    /**
     * Gets characteristic.
     *
     * @return the characteristic
     */
    public List<Map<String, Object>> getCharacteristic() { return characteristic; }

    /**
     * Sets characteristic.
     *
     * @param characteristic the characteristic
     */
    public void setCharacteristic(List<Map<String, Object>> characteristic) { this.characteristic = characteristic; }

    /**
     * Gets external reference.
     *
     * @return the external reference
     */
    public List<ExternalReference> getExternalReference() { return externalReference; }

    /**
     * Sets external reference.
     *
     * @param externalReference the external reference
     */
    public void setExternalReference(List<ExternalReference> externalReference)
    { this.externalReference = externalReference; }
}
