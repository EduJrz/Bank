package com.cuentas.demo.filter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.io.BufferedReader;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class CachedBodyHttpServletRequestTest {

    @Test
    void testInputStreamAndReaderAreCached() throws IOException {
        String body = "{\"dummy\":\"data\"}";
        MockHttpServletRequest request = new MockHttpServletRequest();
        CachedBodyHttpServletRequest cachedRequest = new CachedBodyHttpServletRequest(request, body);

        // Validar la lectura a través de getReader
        BufferedReader reader = cachedRequest.getReader();
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        assertEquals(body, sb.toString());

        // Validar que se pueda volver a leer mediante getInputStream (cache)
        byte[] bytes = cachedRequest.getInputStream().readAllBytes();
        assertEquals(body, new String(bytes));

        // Validar atributos del InputStream subyacente
        var inputStream = cachedRequest.getInputStream();
        assertTrue(inputStream.isReady());
        assertFalse(inputStream.isFinished());
        inputStream.readAllBytes();
        assertTrue(inputStream.isFinished());

        // setReadListener lanza UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> inputStream.setReadListener(null));
    }
}
