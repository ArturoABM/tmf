package mx.att.digital.api.tmf632.connectors.query;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Connector query factory test.
 */
class ConnectorQueryFactoryTest {

    private ConnectorQueryFactory factory;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        factory = new ConnectorQueryFactory();
    }

    /**
     * Test build prepaid path with valid id.
     */
    @Test
    void testBuildPrepaidPath_WithValidId() {
        // Act
        String result = factory.buildPrepaidPath("12345");

        // Assert
        assertEquals("customer?objectId=0-1-5-12345", result);
    }

    /**
     * Test build prepaid path with null id.
     */
    @Test
    void testBuildPrepaidPath_WithNullId() {
        // Act
        String result = factory.buildPrepaidPath(null);

        // Assert
        assertEquals("customer?objectId=0-1-5-", result);
    }

    /**
     * Test build prepaid path with empty id.
     */
    @Test
    void testBuildPrepaidPath_WithEmptyId() {
        // Act
        String result = factory.buildPrepaidPath("   ");

        // Assert
        assertEquals("customer?objectId=0-1-5-", result);
    }

    /**
     * Test build prepaid path with whitespace id.
     */
    @Test
    void testBuildPrepaidPath_WithWhitespaceId() {
        // Act
        String result = factory.buildPrepaidPath("  12345  ");

        // Assert
        assertEquals("customer?objectId=0-1-5-12345", result);
    }

    /**
     * Test build pospaid path with valid id.
     */
    @Test
    void testBuildPospaidPath_WithValidId() {
        // Act
        String result = factory.buildPospaidPath("67890");

        // Assert
        assertEquals("customer?customerid=67890", result);
    }

    /**
     * Test build pospaid path with null id.
     */
    @Test
    void testBuildPospaidPath_WithNullId() {
        // Act
        String result = factory.buildPospaidPath(null);

        // Assert
        assertEquals("customer?customerid=", result);
    }

    /**
     * Test build pospaid path with empty id.
     */
    @Test
    void testBuildPospaidPath_WithEmptyId() {
        // Act
        String result = factory.buildPospaidPath("   ");

        // Assert
        assertEquals("customer?customerid=", result);
    }

    /**
     * Test build pospaid path with whitespace id.
     */
    @Test
    void testBuildPospaidPath_WithWhitespaceId() {
        // Act
        String result = factory.buildPospaidPath("  67890  ");

        // Assert
        assertEquals("customer?customerid=67890", result);
    }

    /**
     * Test join with both valid parameters.
     */
    @Test
    void testJoin_WithBothValidParameters() {
        // Act
        String result = factory.join("http://localhost:8080", "api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    /**
     * Test join with trailing slash in base url.
     */
    @Test
    void testJoin_WithTrailingSlashInBaseUrl() {
        // Act
        String result = factory.join("http://localhost:8080/", "api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    /**
     * Test join with leading slash in path.
     */
    @Test
    void testJoin_WithLeadingSlashInPath() {
        // Act
        String result = factory.join("http://localhost:8080", "/api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    /**
     * Test join with both slashes.
     */
    @Test
    void testJoin_WithBothSlashes() {
        // Act
        String result = factory.join("http://localhost:8080/", "/api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    /**
     * Test join with null base url.
     */
    @Test
    void testJoin_WithNullBaseUrl() {
        // Act
        String result = factory.join(null, "api/customer");

        // Assert
        assertEquals("api/customer", result);
    }

    /**
     * Test join with null path.
     */
    @Test
    void testJoin_WithNullPath() {
        // Act
        String result = factory.join("http://localhost:8080", null);

        // Assert
        assertEquals("http://localhost:8080/", result);
    }

    /**
     * Test join with empty path.
     */
    @Test
    void testJoin_WithEmptyPath() {
        // Act
        String result = factory.join("http://localhost:8080", "");

        // Assert
        assertEquals("http://localhost:8080/", result);
    }
}
