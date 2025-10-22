package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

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
}
