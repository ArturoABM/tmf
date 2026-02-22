package mx.att.digital.api.tmf632.error.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for DomainExceptionHandler using MockMvc.
 * This test uses a real Spring MVC context to verify @RestControllerAdvice behavior.
 */
@WebMvcTest(DomainExceptionHandlerIntegrationTest.TestController.class)
@ContextConfiguration(classes = {DomainExceptionHandler.class, DomainExceptionHandlerIntegrationTest.TestController.class})
class DomainExceptionHandlerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Handle method argument not valid exception returns formatted validation errors.
     *
     * @throws Exception the exception
     */
    @Test
    void handleMethodArgumentNotValidException_returnsFormattedValidationErrors() throws Exception {
        mockMvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("30"))
            .andExpect(jsonPath("$.reason").value("Formato Invalido"))
            .andExpect(jsonPath("$.details.name").exists());
    }

    /**
     * Handle validation response exception returns custom error format.
     *
     * @throws Exception the exception
     */
    @Test
    void handleValidationResponseException_returnsCustomErrorFormat() throws Exception {
        mockMvc.perform(get("/test/validation-error"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("400"))
            .andExpect(jsonPath("$.reason").value("Custom validation failed"))
            .andExpect(jsonPath("$.details").value("Field X is invalid"));
    }

    /**
     * Handle generic exception returns 500 with message.
     *
     * @throws Exception the exception
     */
    @Test
    void handleGenericException_returns500WithMessage() throws Exception {
        mockMvc.perform(get("/test/generic-error"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value("500"))
            .andExpect(jsonPath("$.reason").value("Error interno del servidor"))
            .andExpect(jsonPath("$.details").value("Simulated generic error"));
    }

    /**
     * Test controller for triggering exceptions.
     */
    @RestController
    @RequestMapping("/test")
    @Validated
    static class TestController {

        /**
         * Validate payload string.
         *
         * @param payload the payload
         * @return the string
         */
        @PostMapping("/validate")
        public String validatePayload(@Valid @RequestBody TestPayload payload) {
            return "OK";
        }

        /**
         * Throw validation error string.
         *
         * @return the string
         */
        @GetMapping("/validation-error")
        public String throwValidationError() {
            throw new ValidationResponseException("400", "Custom validation failed", "Field X is invalid");
        }

        /**
         * Throw generic error string.
         *
         * @return the string
         */
        @GetMapping("/generic-error")
        public String throwGenericError() {
            throw new RuntimeException("Simulated generic error");
        }
    }

    /**
     * Simple DTO for validation testing.
     */
    static class TestPayload {
        @NotBlank(message = "Name must not be blank")
        private String name;

        /**
         * Gets name.
         *
         * @return the name
         */
        public String getName() {
            return name;
        }

        /**
         * Sets name.
         *
         * @param name the name
         */
        public void setName(String name) {
            this.name = name;
        }
    }
}
