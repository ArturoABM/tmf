package mx.att.digital.api.tmf632.mappers;

import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import mx.att.digital.api.tmf632.models.IndividualFVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PartyMapper {
    IndividualDomain toDomain(Individual individual);
    Individual toApi(IndividualDomain individualDomain);
    IndividualDomain toDomainFromIndividualFVO(IndividualFVO individualFVO);

    /**
     * Método auxiliar para que MapStruct pueda convertir de Object a String.
     * Se usará para id, name, etc., cuando el tipo origen sea Object.
     */
    default String map(Object value) {
        return value != null ? value.toString() : null;
    }
}
