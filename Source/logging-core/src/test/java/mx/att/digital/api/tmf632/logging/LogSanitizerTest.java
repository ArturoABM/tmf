package mx.att.digital.api.tmf632.logging;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Class LogSanitizerTest. This class contains unit tests for the
 * LogSanitizer class.
 */
class LogSanitizerTest {

    /**
     * Test sanitizeString with a simple string. This test checks if the method
     * sanitizes a string correctly.
     */
    @Test
	void testSanitizeString_removesNewlinesAndSanitizes() {
		String input = "Prepay\nBalance-Management\r!";
		String expected = "Prepay%Balance-Management%%";
		String result = LogSanitizer.sanitize(input);
		assertEquals(expected, result);
	}

    /**
     * * Test sanitizeObject with a null input. This test checks if the method
     * returns null when the input is null.
     */
    @Test
	void testSanitizeObject_nullInput_returnsNull() {
		assertNull(LogSanitizer.sanitize((Object) null));
	}

    /**
     * Test sanitizeObject with a simple string. This test checks if the method
     * sanitizes a string correctly.
     */
    @Test
	void testSanitizeObject_validObject_returnsSanitizedString() {
		String input = "Hello@World!";
		String expected = "Hello%World%";
		String result = LogSanitizer.sanitize(input);
		assertEquals(expected, result);
	}

    /**
     * Test cleanString with a null input. This test checks if the method returns
     * null when the input is null.
     */
    @Test
	void testCleanString_nullInput_returnsNull() {
		assertNull(LogSanitizer.cleanString(null));
	}

    /**
     * * Test cleanString with a string containing valid characters. * This test
     * checks if the method preserves valid characters.
     */
    @Test
	void testCleanString_validCharacters_preserved() {
		String input = "abc123-_=:/#()";
		String result = LogSanitizer.cleanString(input);
		assertEquals(input, result);
	}

    /**
     * Test cleanString with a string containing special characters.
     */
    @Test
	void testCleanString_invalidCharacters_replacedWithPercent() {
		String input = "abc$%^";
		String expected = "abc%%%";
		String result = LogSanitizer.cleanString(input);
		assertEquals(expected, result);
	}

    /**
     * Test sanitizeObject with a simple string.
     */
    @Test
	void testSanitizeObject_withCircularReference() {
		class Node {
			String value;
			Node next;

			Node(String value) {
				this.value = value;
			}
		}

		Node node1 = new Node("A");
		Node node2 = new Node("B");
		node1.next = node2;
		node2.next = node1;

		Object sanitized = LogSanitizer.sanitizeObject(node1);
		Object sanitizedObj2 = LogSanitizer.sanitizeObject(node2);
		assertNotNull(sanitized);
		assertNotNull(sanitizedObj2);
	}

    /**
     * Test sanitizeObject with a simple string.
     */
    @Test
	void testSanitizeException_nullInput_returnsNull() {
		assertNull(LogSanitizer.sanitizeException(null));
	}

    /**
     * Test sanitize exception valid exception returns sanitized message.
     */
    @Test
	void testSanitizeException_validException_returnsSanitizedMessage() {
		Exception ex = new Exception("Test exception");
		String result = LogSanitizer.sanitizeException(ex);
		assertEquals("Exception: Test exception", result);
	}

    /**
     * Test sanitizeObject with a simple string.
     */
    @Test
	void testPrivateConstructor_throwsException() {
		assertThrows(InvocationTargetException.class, () -> {
			var constructor = LogSanitizer.class.getDeclaredConstructor();
			constructor.setAccessible(true);
			constructor.newInstance();
		});
	}

    /**
     * Test sanitizeObject with a collection that contains special characters.
     */
    @Test
	void testSanitizeObject_collection() {
		// Crear una lista con elementos que contienen caracteres especiales
		List<String> inputList = Arrays.asList("Hello%Prepay", "Java%Rocky", "Test%Case");

		// Llamar al método sanitizeObject
		Object sanitized = LogSanitizer.sanitizeObject(inputList);

		// Verificar que el resultado es una lista de cadenas sanitizadas
		assertTrue(sanitized instanceof List);
		List<?> sanitizedList = (List<?>) sanitized;
		assertEquals(3, sanitizedList.size());
		assertTrue(sanitizedList.get(0) instanceof String);
		assertTrue(sanitizedList.get(1) instanceof String);
		assertTrue(sanitizedList.get(2) instanceof String);
		assertEquals("Hello%Prepay", sanitizedList.get(0));
		assertEquals("Java%Rocky", sanitizedList.get(1));
		assertEquals("Test%Case", sanitizedList.get(2));
	}

    /**
     * * Test sanitizeObject with a map that contains special characters in keys and
     * values. This test checks if the method can handle maps with special
     * characters.
     */
    @Test
	void testSanitizeObject_map() {
		// Crear un mapa con claves y valores que contienen caracteres especiales
		Map<String, String> inputMap = new HashMap<>();
		inputMap.put("key1", "Value@One");
		inputMap.put("key2", "Value$Two");
		inputMap.put("key3", "Value%Three");

		// Llamar al método sanitizeObject
		Object sanitized = LogSanitizer.sanitizeObject(inputMap);

		// Verificar que el resultado es un mapa con claves y valores sanitizados
		assertTrue(sanitized instanceof Map);
		Map<?, ?> sanitizedMap = (Map<?, ?>) sanitized;
		assertEquals(3, sanitizedMap.size());
		assertTrue(sanitizedMap.containsKey("key1"));
		assertTrue(sanitizedMap.containsKey("key2"));
		assertTrue(sanitizedMap.containsKey("key3"));
		assertEquals("Value%One", sanitizedMap.get("key1"));
		assertEquals("Value%Two", sanitizedMap.get("key2"));
		assertEquals("Value%Three", sanitizedMap.get("key3"));
	}

    /**
     * Test sanitizeObject with a map that contains collections as values. This test
     * checks if the method can handle complex objects like maps with lists.
     */
    @Test
	void testSanitizeObject_mapWithCollection() {
		// Crear un mapa con claves y valores que son listas de cadenas
		Map<String, List<String>> inputMap = new HashMap<>();
		inputMap.put("group1", Arrays.asList("Alice", "Bob"));
		inputMap.put("group2", Arrays.asList("Charlie", "David"));

		// Llamar al método sanitizeObject
		Object sanitized = LogSanitizer.sanitizeObject(inputMap);

		// Verificar que el resultado es un mapa con claves y valores sanitizados
		assertTrue(sanitized instanceof Map);
		Map<?, ?> sanitizedMap = (Map<?, ?>) sanitized;
		assertEquals(2, sanitizedMap.size());
		assertTrue(sanitizedMap.containsKey("group1"));
		assertTrue(sanitizedMap.containsKey("group2"));
		List<?> group1 = (List<?>) sanitizedMap.get("group1");
		List<?> group2 = (List<?>) sanitizedMap.get("group2");
		assertEquals("Alice", group1.get(0));
		assertEquals("Bob", group1.get(1));
		assertEquals("Charlie", group2.get(0));
		assertEquals("David", group2.get(1));
	}

    /**
     * Test sanitizeObject with a complex object that has sensitive fields.
     *
     * @throws NoSuchFieldException   the no such field exception
     * @throws IllegalAccessException the illegal access exception
     */
    @Test
	void testSanitizeObject_fieldAccessThrowsIllegalAccessException_logsWarning()
			throws NoSuchFieldException, IllegalAccessException {
		// Crear una clase de prueba con un campo privado
		class TestClass {
			private String sensitiveData = "secret";
		}

		// Crear una instancia de la clase de prueba
		TestClass testObject = new TestClass();

		// Obtener el campo privado
		Field field = TestClass.class.getDeclaredField("sensitiveData");
		field.setAccessible(true);

		// Simular que el campo es privado y no accesible
		field.set(testObject, "newSecret");

		// Llamar al método sanitizeObject
		Object sanitizedObject = LogSanitizer.sanitizeObject(testObject);

		// Verificar que el campo fue sanitizado correctamente
		assertTrue(sanitizedObject instanceof Map);
		assertNull(LogSanitizer.sanitizeObject(null));
		Map<String, Object> sanitizedMap = (Map<String, Object>) sanitizedObject;
		assertEquals("***", sanitizedMap.get("sensitiveData"));
	}

    /**
     * Test sanitize String sample with a sensitiveString.
     */
    @Test
	void sanitize_inputString() {
		// Crear un mapa con claves y valores que contienen caracteres especiales
		Map<String, String> inputMap = new HashMap<>();
		inputMap.put("key1", LogSanitizer.sanitize("Value@One"));

		// Llamar al método sanitizeObject
		Object sanitized = LogSanitizer.sanitizeObject(inputMap);

		// Verificar que el resultado es un mapa con claves y valores sanitizados
		assertTrue(sanitized instanceof Map);
		Map<?, ?> sanitizedMap = (Map<?, ?>) sanitized;
		assertNull(LogSanitizer.sanitize(null));
		assertEquals(1, sanitizedMap.size());
		assertTrue(sanitizedMap.containsKey("key1"));
		assertEquals("Value%One", sanitizedMap.get("key1"));
	}

    /**
     * Test sanitize Object type String with a sensitiveString.
     */
    @Test
	void testSanitizeObjetString_Input_returnsNotNull() {
		assertNotNull(LogSanitizer.sanitizeObject((String) "Value%One"));
	}

    /**
     * Test sanitize Object type Number with a sensitive.
     */
    @Test
	void testSanitizeObjetNumber_Input_returnsNotNull() {
		assertNotNull(LogSanitizer.sanitizeObject((Number) 1L));
	}

    /**
     * Test sanitize Object type Boolean with a sensitive.
     */
    @Test
	void testSanitizeObjetBoolean_Input_returnsNotNull() {
		assertNotNull(LogSanitizer.sanitizeObject((Boolean) true));
	}
}
