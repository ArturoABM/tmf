package mx.att.digital.api.tmf632.error.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Class ExternalSystemErrorTest.
 */
class ExternalSystemErrorTest {

    /**
     * Test constructor and message.
     */
    @Test
	void testConstructorAndMessage() {
		String errorMessage = "External system failure";
		ExternalSystemError error = new ExternalSystemError(errorMessage);

		// Verifica que el mensaje del error sea el esperado
		assertEquals(errorMessage, error.getMessage());

		// Verifica que la clase sea una instancia de RuntimeException
		assertInstanceOf(RuntimeException.class, error);
	}

    /**
     * Test constructor with json processing exception.
     */
    @Test
	void testConstructorWithJsonProcessingException() {
		JsonProcessingException jpe = new JsonProcessingException("JSON parse error") {};
		ExternalSystemError error = new ExternalSystemError(jpe);

		assertNotNull(error.getCause());
		assertEquals(jpe, error.getCause());
		assertInstanceOf(RuntimeException.class, error);
	}

    /**
     * Test get code.
     */
    @Test
	void testGetCode() {
		ExternalSystemError error = new ExternalSystemError("test error");

		assertEquals("30", error.getCode());
	}

    /**
     * Test get reason.
     */
    @Test
	void testGetReason() {
		ExternalSystemError error = new ExternalSystemError("test error");

		assertEquals("Falló", error.getReason());
	}

    /**
     * Test constructor with null message.
     */
    @Test
	void testConstructorWithNullMessage() {
		ExternalSystemError error = new ExternalSystemError((String) null);

		assertNull(error.getMessage());
		assertEquals("30", error.getCode());
		assertEquals("Falló", error.getReason());
	}

    /**
     * Test constructor with empty message.
     */
    @Test
	void testConstructorWithEmptyMessage() {
		ExternalSystemError error = new ExternalSystemError("");

		assertEquals("", error.getMessage());
		assertEquals("30", error.getCode());
		assertEquals("Falló", error.getReason());
	}

    /**
     * Test constructor with json processing exception and message.
     */
    @Test
	void testConstructorWithJsonProcessingExceptionAndMessage() {
		JsonProcessingException jpe = new JsonProcessingException("Detailed JSON error") {};
		ExternalSystemError error = new ExternalSystemError(jpe);

		assertEquals("Detailed JSON error", error.getCause().getMessage());
		assertSame(jpe, error.getCause());
	}

    /**
     * Test multiple instances have same code and reason.
     */
    @Test
	void testMultipleInstances_haveSameCodeAndReason() {
		ExternalSystemError error1 = new ExternalSystemError("error1");
		ExternalSystemError error2 = new ExternalSystemError("error2");

		assertEquals(error1.getCode(), error2.getCode());
		assertEquals(error1.getReason(), error2.getReason());
		assertNotEquals(error1.getMessage(), error2.getMessage());
	}

    /**
     * Test code is consistent across constructors.
     */
    @Test
	void testCodeIsConsistentAcrossConstructors() {
		ExternalSystemError errorString = new ExternalSystemError("string error");
		JsonProcessingException jpe = new JsonProcessingException("json error") {};
		ExternalSystemError errorJson = new ExternalSystemError(jpe);

		assertEquals(errorString.getCode(), errorJson.getCode());
		assertEquals(errorString.getReason(), errorJson.getReason());
	}
}
