package mx.att.digital.api.tmf632.infrastructure.out.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.security.KeyStore;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestTemplateConfig632Test {

    private RestTemplateConfig632 config;

    @BeforeEach
    void setUp() {
        config = new RestTemplateConfig632();
    }

    @Test
    void restTemplate632_success() throws Exception {
        // 1) Generate an in-memory empty JKS truststore
        char[] pwd = "pass".toCharArray();
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, pwd);

        File tsFile = File.createTempFile("truststore", ".jks");
        tsFile.deleteOnExit();
        try (OutputStream out = new FileOutputStream(tsFile)) {
            ks.store(out, pwd);
        }

        // 2) Inject fields via ReflectionTestUtils
        Resource trustStoreRes = new FileSystemResource(tsFile);
        ReflectionTestUtils.setField(config, "trustStore", trustStoreRes);
        ReflectionTestUtils.setField(config, "trustStorePassword", "pass");

        // 3) Call and verify
        RestTemplate tpl = config.restTemplate632();
        assertNotNull(tpl, "RestTemplate must not be null");
        assertTrue(tpl.getRequestFactory() instanceof HttpComponentsClientHttpRequestFactory);

    }

    @Test
    void restTemplate632_throwsOnResourceError() throws Exception {
        // 1) Mock Resource.getURL() to throw
        Resource badRes = mock(Resource.class);
        when(badRes.getURL()).thenThrow(new IOException("broken"));
        ReflectionTestUtils.setField(config, "trustStore", badRes);
        ReflectionTestUtils.setField(config, "trustStorePassword", "pw");

        // 2) Expect IllegalStateException wrapping the IOException
        IllegalStateException ex =
            assertThrows(IllegalStateException.class, () -> config.restTemplate632());
        assertTrue(ex.getMessage().contains("Error configurando SSL para TMF632"));
        assertNotNull(ex.getCause());
        assertEquals(IOException.class, ex.getCause().getClass());
        assertEquals("broken", ex.getCause().getMessage());
    }
}
