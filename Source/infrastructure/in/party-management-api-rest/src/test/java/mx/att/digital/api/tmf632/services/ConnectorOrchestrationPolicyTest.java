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

    @BeforeEach
    void setUp() {
        policy = new ConnectorOrchestrationPolicy();
    }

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

    @Test
    void testResolveIndividual_BothEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(
                Optional.empty(),
                Optional.empty()
        );

        assertFalse(result.isPresent());
    }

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

    @Test
    void testResolveIndividual_BothNull_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(null, null);

        assertFalse(result.isPresent());
    }

    @Test
    void testResolveIndividual_PrepaidNullPospaidEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveIndividual(null, Optional.empty());

        assertFalse(result.isPresent());
    }

    @Test
    void testResolveOrganization_PospaidPresent_ReturnsPospaid() {
        String pospaidData = "organization-data";

        Optional<String> result = policy.resolveOrganization(Optional.of(pospaidData));

        assertTrue(result.isPresent());
        assertEquals(pospaidData, result.get());
    }

    @Test
    void testResolveOrganization_PospaidEmpty_ReturnsEmpty() {
        Optional<String> result = policy.resolveOrganization(Optional.empty());

        assertFalse(result.isPresent());
    }

    @Test
    void testResolveOrganization_PospaidNull_ReturnsEmpty() {
        Optional<String> result = policy.resolveOrganization(null);

        assertFalse(result.isPresent());
    }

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

        TestData(String name, int id) {
            this.name = name;
            this.id = id;
        }

        String getName() {
            return name;
        }

        int getId() {
            return id;
        }
    }
}
