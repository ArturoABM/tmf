package mx.att.digital.api.tmf632.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Represents an organization party in the TMF632 Party Management API.
 * An organization is a legal entity that may have multiple characteristics,
 * contact points, and external references. This model follows the TMF632
 * specification for organization party representation.
 */
public class Organization {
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
    private boolean isLegalEntity;
    private String tradingName;
    private List<Map<String, Object>> contactMedium;
    private List<Map<String, Object>> characteristic;
    private TimePeriod existsDuring;
    private List<ExternalReference> externalReference;

    /**
     * Represents a time period with start and end date/time.
     * Used to specify when an organization exists or is valid.
     */
    public static class TimePeriod {
        private String startDateTime;
        private String endDateTime;

        /**
         * Gets start date time.
         *
         * @return the start date time
         */
        public String getStartDateTime() { return startDateTime; }

        /**
         * Sets start date time.
         *
         * @param startDateTime the start date time
         */
        public void setStartDateTime(String startDateTime) { this.startDateTime = startDateTime; }

        /**
         * Gets end date time.
         *
         * @return the end date time
         */
        public String getEndDateTime() { return endDateTime; }

        /**
         * Sets end date time.
         *
         * @param endDateTime the end date time
         */
        public void setEndDateTime(String endDateTime) { this.endDateTime = endDateTime; }
    }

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
     * Gets is legal entity.
     *
     * @return the is legal entity
     */
    public boolean getIsLegalEntity() { return isLegalEntity; }

    /**
     * Sets is legal entity.
     *
     * @param isLegalEntity the is legal entity
     */
    public void setIsLegalEntity(boolean isLegalEntity) { this.isLegalEntity = isLegalEntity; }

    /**
     * Gets trading name.
     *
     * @return the trading name
     */
    public String getTradingName() { return tradingName; }

    /**
     * Sets trading name.
     *
     * @param tradingName the trading name
     */
    public void setTradingName(String tradingName) { this.tradingName = tradingName; }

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
     * Gets exists during.
     *
     * @return the exists during
     */
    public TimePeriod getExistsDuring() { return existsDuring; }

    /**
     * Sets exists during.
     *
     * @param existsDuring the exists during
     */
    public void setExistsDuring(TimePeriod existsDuring) { this.existsDuring = existsDuring; }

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
