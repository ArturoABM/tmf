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
         * @param startDdateTime the start date time
         */
        public void setStartDateTime(String startDdateTime) { this.startDateTime = startDdateTime; }

        /**
         * Gets end date time.
         *
         * @return the end date time
         */
        public String getEndDateTime() { return endDateTime; }

        /**
         * Sets end date time.
         *
         * @param endDdateTime the end date time
         */
        public void setEndDateTime(String endDdateTime) { this.endDateTime = endDdateTime; }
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
     * @param iid the id
     */
    public void setId(String iid) { this.id = iid; }

    /**
     * Gets type.
     *
     * @return the type
     */
    public String getType() { return type; }

    /**
     * Sets type.
     *
     * @param typee the type
     */
    public void setType(String typee) { this.type = typee; }

    /**
     * Gets base type.
     *
     * @return the base type
     */
    public String getBaseType() { return baseType; }

    /**
     * Sets base type.
     *
     * @param baseTypee the base type
     */
    public void setBaseType(String baseTypee) { this.baseType = baseTypee; }

    /**
     * Gets schema location.
     *
     * @return the schema location
     */
    public String getSchemaLocation() { return schemaLocation; }

    /**
     * Sets schema location.
     *
     * @param scchemaLocation the schema location
     */
    public void setSchemaLocation(String scchemaLocation) { this.schemaLocation = scchemaLocation; }

    /**
     * Gets href.
     *
     * @return the href
     */
    public String getHref() { return href; }

    /**
     * Sets href.
     *
     * @param hrref the href
     */
    public void setHref(String hrref) { this.href = hrref; }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() { return name; }

    /**
     * Sets name.
     *
     * @param nname the name
     */
    public void setName(String nname) { this.name = nname; }

    /**
     * Gets status.
     *
     * @return the status
     */
    public String getStatus() { return status; }

    /**
     * Sets status.
     *
     * @param statuus the status
     */
    public void setStatus(String statuus) { this.status = statuus; }

    /**
     * Gets is legal entity.
     *
     * @return the is legal entity
     */
    public boolean getIsLegalEntity() { return isLegalEntity; }

    /**
     * Sets is legal entity.
     *
     * @param isLegallEntity the is legal entity
     */
    public void setIsLegalEntity(boolean isLegallEntity) { this.isLegalEntity = isLegallEntity; }

    /**
     * Gets trading name.
     *
     * @return the trading name
     */
    public String getTradingName() { return tradingName; }

    /**
     * Sets trading name.
     *
     * @param tradinggName the trading name
     */
    public void setTradingName(String tradinggName) { this.tradingName = tradinggName; }

    /**
     * Gets contact medium.
     *
     * @return the contact medium
     */
    public List<Map<String, Object>> getContactMedium() { return contactMedium; }

    /**
     * Sets contact medium.
     *
     * @param contactMeedium the contact medium
     */
    public void setContactMedium(List<Map<String, Object>> contactMeedium) { this.contactMedium = contactMeedium; }

    /**
     * Gets characteristic.
     *
     * @return the characteristic
     */
    public List<Map<String, Object>> getCharacteristic() { return characteristic; }

    /**
     * Sets characteristic.
     *
     * @param characteeristic the characteristic
     */
    public void setCharacteristic(List<Map<String, Object>> characteeristic) { this.characteristic = characteeristic; }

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
     * @param extternalReference the external reference
     */
    public void setExternalReference(List<ExternalReference> extternalReference)
    { this.externalReference = extternalReference; }
}
