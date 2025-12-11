package mx.att.digital.api.tmf632.mappers;

import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualFVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper interface for Party entity transformations.
 * Provides bidirectional mapping between domain models and API/FVO representations.
 * Configured to ignore unmapped target properties for flexibility.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PartyMapper {

    /**
     * Converts an Individual API model to domain model.
     *
     * @param individual the API individual model
     * @return the domain individual model
     */
    IndividualDomain toDomain(Individual individual);

    /**
     * Converts an Individual domain model to API model.
     *
     * @param individualDomain the domain individual model
     * @return the API individual model
     */
    Individual toApi(IndividualDomain individualDomain);

    /**
     * Converts an IndividualFVO to domain model.
     *
     * @param individualFVO the FVO individual model
     * @return the domain individual model
     */
    IndividualDomain toDomainFromIndividualFVO(IndividualFVO individualFVO);

    /**
     * Helper method for MapStruct to convert Object to String.
     * Used for id, name, and other fields when the source type is Object.
     *
     * @param value the object value to convert
     * @return string representation of the value, or null if value is null
     */
    default String map(Object value) {
        return value != null ? value.toString() : null;
    }
}
