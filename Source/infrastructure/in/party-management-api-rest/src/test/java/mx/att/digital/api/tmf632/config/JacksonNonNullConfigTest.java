package mx.att.digital.api.tmf632.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for JacksonNonNullConfig.
 * Verifies that the ObjectMapper bean is configured to exclude null values from JSON serialization.
 */
class JacksonNonNullConfigTest {

    /**
     * Tmf 632 object mapper is not null.
     */
    @Test
    void tmf632ObjectMapper_isNotNull() {
        JacksonNonNullConfig config = new JacksonNonNullConfig();
        ObjectMapper mapper = config.tmf632ObjectMapper();

        assertNotNull(mapper, "ObjectMapper should not be null");
    }

    /**
     * Tmf 632 object mapper has non null serialization inclusion.
     */
    @Test
    void tmf632ObjectMapper_hasNonNullSerializationInclusion() {
        JacksonNonNullConfig config = new JacksonNonNullConfig();
        ObjectMapper mapper = config.tmf632ObjectMapper();

        assertEquals(JsonInclude.Include.NON_NULL,
                     mapper.getSerializationConfig().getDefaultPropertyInclusion().getValueInclusion(),
                     "ObjectMapper should be configured with NON_NULL serialization");
    }

    /**
     * Tmf 632 object mapper excludes null values in serialization.
     *
     * @throws JsonProcessingException the json processing exception
     */
    @Test
    void tmf632ObjectMapper_excludesNullValuesInSerialization() throws JsonProcessingException {
        JacksonNonNullConfig config = new JacksonNonNullConfig();
        ObjectMapper mapper = config.tmf632ObjectMapper();

        // Create test object with null values
        Map<String, Object> testData = new HashMap<>();
        testData.put("name", "John");
        testData.put("age", 30);
        testData.put("address", null);
        testData.put("phone", null);

        String json = mapper.writeValueAsString(testData);

        // Verify null fields are not included
        assertFalse(json.contains("address"), "JSON should not contain null field 'address'");
        assertFalse(json.contains("phone"), "JSON should not contain null field 'phone'");
        assertTrue(json.contains("name"), "JSON should contain non-null field 'name'");
        assertTrue(json.contains("age"), "JSON should contain non-null field 'age'");
    }

    /**
     * Tmf 632 object mapper includes non null values.
     *
     * @throws JsonProcessingException the json processing exception
     */
    @Test
    void tmf632ObjectMapper_includesNonNullValues() throws JsonProcessingException {
        JacksonNonNullConfig config = new JacksonNonNullConfig();
        ObjectMapper mapper = config.tmf632ObjectMapper();

        TestDto dto = new TestDto();
        dto.setField1("value1");
        dto.setField2("value2");
        dto.setNullField(null);

        String json = mapper.writeValueAsString(dto);

        assertTrue(json.contains("field1"), "JSON should contain field1");
        assertTrue(json.contains("field2"), "JSON should contain field2");
        assertFalse(json.contains("nullField"), "JSON should not contain nullField");
    }

    /**
     * Constructor can be instantiated.
     */
    @Test
    void constructor_canBeInstantiated() {
        JacksonNonNullConfig config = new JacksonNonNullConfig();
        assertNotNull(config, "JacksonNonNullConfig should be instantiable");
    }

    /**
     * Simple DTO for testing serialization.
     */
    static class TestDto {
        private String field1;
        private String field2;
        private String nullField;

        /**
         * Gets field 1.
         *
         * @return the field 1
         */
        public String getField1() {
            return field1;
        }

        /**
         * Sets field 1.
         *
         * @param field1 the field 1
         */
        public void setField1(String field1) {
            this.field1 = field1;
        }

        /**
         * Gets field 2.
         *
         * @return the field 2
         */
        public String getField2() {
            return field2;
        }

        /**
         * Sets field 2.
         *
         * @param field2 the field 2
         */
        public void setField2(String field2) {
            this.field2 = field2;
        }

        /**
         * Gets null field.
         *
         * @return the null field
         */
        public String getNullField() {
            return nullField;
        }

        /**
         * Sets null field.
         *
         * @param nullField the null field
         */
        public void setNullField(String nullField) {
            this.nullField = nullField;
        }
    }
}
