package mx.att.digital.api.tmf632.connectors.query;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectorQueryFactoryTest {

    private ConnectorQueryFactory factory;

    @BeforeEach
    void setUp() {
        factory = new ConnectorQueryFactory();
    }

    @Test
    void testBuildPrepaidPath_WithValidId() {
        // Act
        String result = factory.buildPrepaidPath("12345");

        // Assert
        assertEquals("customer?objectId=0-1-5-12345", result);
    }

    @Test
    void testBuildPrepaidPath_WithNullId() {
        // Act
        String result = factory.buildPrepaidPath(null);

        // Assert
        assertEquals("customer?objectId=0-1-5-", result);
    }

    @Test
    void testBuildPrepaidPath_WithEmptyId() {
        // Act
        String result = factory.buildPrepaidPath("   ");

        // Assert
        assertEquals("customer?objectId=0-1-5-", result);
    }

    @Test
    void testBuildPrepaidPath_WithWhitespaceId() {
        // Act
        String result = factory.buildPrepaidPath("  12345  ");

        // Assert
        assertEquals("customer?objectId=0-1-5-12345", result);
    }

    @Test
    void testBuildPospaidPath_WithValidId() {
        // Act
        String result = factory.buildPospaidPath("67890");

        // Assert
        assertEquals("customer?customerid=67890", result);
    }

    @Test
    void testBuildPospaidPath_WithNullId() {
        // Act
        String result = factory.buildPospaidPath(null);

        // Assert
        assertEquals("customer?customerid=", result);
    }

    @Test
    void testBuildPospaidPath_WithEmptyId() {
        // Act
        String result = factory.buildPospaidPath("   ");

        // Assert
        assertEquals("customer?customerid=", result);
    }

    @Test
    void testBuildPospaidPath_WithWhitespaceId() {
        // Act
        String result = factory.buildPospaidPath("  67890  ");

        // Assert
        assertEquals("customer?customerid=67890", result);
    }

    @Test
    void testJoin_WithBothValidParameters() {
        // Act
        String result = factory.join("http://localhost:8080", "api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    @Test
    void testJoin_WithTrailingSlashInBaseUrl() {
        // Act
        String result = factory.join("http://localhost:8080/", "api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    @Test
    void testJoin_WithLeadingSlashInPath() {
        // Act
        String result = factory.join("http://localhost:8080", "/api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    @Test
    void testJoin_WithBothSlashes() {
        // Act
        String result = factory.join("http://localhost:8080/", "/api/customer");

        // Assert
        assertEquals("http://localhost:8080/api/customer", result);
    }

    @Test
    void testJoin_WithNullBaseUrl() {
        // Act
        String result = factory.join(null, "api/customer");

        // Assert
        assertEquals("api/customer", result);
    }

    @Test
    void testJoin_WithNullPath() {
        // Act
        String result = factory.join("http://localhost:8080", null);

        // Assert
        assertEquals("http://localhost:8080/", result);
    }

    @Test
    void testJoin_WithEmptyPath() {
        // Act
        String result = factory.join("http://localhost:8080", "");

        // Assert
        assertEquals("http://localhost:8080/", result);
    }
}
