package mx.att.digital.api.tmf632.adapters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mx.att.digital.api.tmf632.models.Individual;
import mx.att.digital.api.tmf632.models.IndividualDomain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PartyResponseAdapterIndividualTest {

  private final PartyResponseAdapter adapter = new PartyResponseAdapter();

  @Test
@DisplayName("Individual: serialización NON_EMPTY omite claves nulas")
void jackson_non_empty_serialization() throws Exception {
    IndividualDomain domain = mock(IndividualDomain.class);
    when(domain.getId()).thenReturn("X");
    when(domain.getName()).thenReturn(""); // Mock devuelve string vacío

    Individual dto = adapter.toIndividualDto(domain, null);

    // DEBUG AVANZADO: Analizar el objeto DTO completamente
    System.out.println("=== DEBUG AVANZADO: ANÁLISIS COMPLETO DEL DTO ===");
    System.out.println("DTO.toString(): " + dto.toString());
    
    // Verificar todos los campos usando reflection
    java.lang.reflect.Field[] fields = Individual.class.getDeclaredFields();
    for (java.lang.reflect.Field field : fields) {
        field.setAccessible(true);
        try {
            Object value = field.get(dto);
            System.out.println("Campo '" + field.getName() + "': " + value + " (tipo: " + (value != null ? value.getClass().getSimpleName() : "null") + ")");
        } catch (Exception e) {
            System.out.println("Campo '" + field.getName() + "': ERROR - " + e.getMessage());
        }
    }

    ObjectMapper mapper = new ObjectMapper();
    mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
    mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    String json = mapper.writeValueAsString(dto);
    
    System.out.println("=== ANÁLISIS DETALLADO DEL JSON ===");
    System.out.println("JSON: " + json);
    
    // Parsear el JSON para análisis preciso
    com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(json);
    System.out.println("Campos en nivel raíz:");
    jsonNode.fieldNames().forEachRemaining(fieldName -> {
        System.out.println(" - " + fieldName + ": " + jsonNode.get(fieldName));
    });
    
    boolean hasNameField = jsonNode.has("name");
    System.out.println("Tiene campo 'name' al nivel raíz: " + hasNameField);
    if (hasNameField) {
        System.out.println("Valor del campo 'name': '" + jsonNode.get("name") + "'");
    }
    
    // VERIFICACIÓN CORREGIDA
    assertFalse(hasNameField, "JSON NO debe contener campo 'name' al nivel raíz cuando es null");
}
}