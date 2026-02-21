package mx.att.digital.api.tmf632.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for ConnectorOrchestrationPolicy.
 */
class ConnectorOrchestrationPolicyTest {

    private ConnectorOrchestrationPolicy policy;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        policy = new ConnectorOrchestrationPolicy();
    }

    /**
     * Test resolve individual prepaid present returns prepaid.
     */
    @Test
    void testResolveIndividual_PrepaidPresent_ReturnsPrepaid() {
        String prepaidData = "prepaid-data";
        String pospaidData = "pospaid-data";

        Optional<String> result = policy.resolveIndividual(
                Optional.of(prepaidData),
                Optional.of(pospaidData)
        );

        assertTrue(result.isPresent());
        assertEquals(prepaidData, result.get());
    }

    /**
     * Test resolve individual only pospaid present returns pospaid.
     */
    @Test
    void testResolveIndividual_OnlyPospaidPresent_ReturnsPospaid() {
        String pospaidData = "pospaid-data";

        Optional<String> result = policy.resolveIndividual(
                Optional.empty(),
                Optional.of(pospaidData)
        );

        assertTrue(result.isPresent());
        assertEquals(pospaidData, result.get());
    }

    /**
     * Test resolve individual both empty returns empty.
     */
    @Test
    void testResolveIndividual_BothEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(
                Optional.empty(),
                Optional.empty()
        );

        assertFalse(result.isPresent());
    }

    /**
     * Test resolve individual prepaid null returns pospaid.
     */
    @Test
    void testResolveIndividual_PrepaidNull_ReturnsPospaid() {
        String pospaidData = "pospaid-data";

        Optional<String> result = policy.resolveIndividual(
                null,
                Optional.of(pospaidData)
        );

        assertTrue(result.isPresent());
        assertEquals(pospaidData, result.get());
    }

    /**
     * Test resolve individual pospaid null returns prepaid.
     */
    @Test
    void testResolveIndividual_PospaidNull_ReturnsPrepaid() {
        String prepaidData = "prepaid-data";

        Optional<String> result = policy.resolveIndividual(
                Optional.of(prepaidData),
                null
        );

        assertTrue(result.isPresent());
        assertEquals(prepaidData, result.get());
    }

    /**
     * Test resolve individual both null returns empty.
     */
    @Test
    void testResolveIndividual_BothNull_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(null, null);

        assertFalse(result.isPresent());
    }

    /**
     * Test resolve individual prepaid null pospaid empty returns empty.
     */
    @Test
    void testResolveIndividual_PrepaidNullPospaidEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(null, Optional.empty());

        assertFalse(result.isPresent());
    }

    /**
     * Test resolve organization pospaid present returns pospaid.
     */
    @Test
    void testResolveOrganization_PospaidPresent_ReturnsPospaid() {
        String pospaidData = "organization-data";

        Optional<String> result = policy.resolveOrganization(Optional.of(pospaidData));

        assertTrue(result.isPresent());
        assertEquals(pospaidData, result.get());
    }

    /**
     * Test resolve organization pospaid empty returns empty.
     */
    @Test
    void testResolveOrganization_PospaidEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveOrganization(Optional.empty());

        assertFalse(result.isPresent());
    }

    /**
     * Test resolve organization pospaid null returns empty.
     */
    @Test
    void testResolveOrganization_PospaidNull_ReturnsEmpty() {
        Optional<String> result = policy.resolveOrganization(null);

        assertFalse(result.isPresent());
    }

    /**
     * Test resolve individual with complex object.
     */
    @Test
    void testResolveIndividual_WithComplexObject() {
        TestData prepaidData = new TestData("prepaid", 123);
        TestData pospaidData = new TestData("pospaid", 456);

        Optional<TestData> result = policy.resolveIndividual(
                Optional.of(prepaidData),
                Optional.of(pospaidData)
        );

        assertTrue(result.isPresent());
        assertEquals("prepaid", result.get().getName());
        assertEquals(123, result.get().getId());
    }

    /**
     * Test resolve organization with complex object.
     */
    @Test
    void testResolveOrganization_WithComplexObject() {
        TestData pospaidData = new TestData("organization", 789);

        Optional<TestData> result = policy.resolveOrganization(Optional.of(pospaidData));

        assertTrue(result.isPresent());
        assertEquals("organization", result.get().getName());
        assertEquals(789, result.get().getId());
    }

    /**
     * Helper class for testing with complex objects.
     */
    private static class TestData {
        private final String name;
        private final int id;

        /**
         * Instantiates a new Test data.
         *
         * @param name the name
         * @param id   the id
         */
        TestData(String name, int id) {
            this.name = name;
            this.id = id;
        }

        /**
         * Gets name.
         *
         * @return the name
         */
        String getName() {
            return name;
        }

        /**
         * Gets id.
         *
         * @return the id
         */
        int getId() {
            return id;
        }
    }
}
