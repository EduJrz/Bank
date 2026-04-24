package com.cuentas.demo.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JWEUtilTest {

    @Mock
    private RSAUtil rsaUtil;

    private JWEUtil jweUtil;

    private PublicKey publicKey;
    private PrivateKey privateKey;

    @BeforeEach
    void setUp() throws Exception {
        // Generar par de claves RSA en memoria (2048 bits)
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        publicKey = keyPair.getPublic();
        privateKey = keyPair.getPrivate();

        when(rsaUtil.getPublicKey()).thenReturn(publicKey);
        when(rsaUtil.getPrivateKey()).thenReturn(privateKey);

        jweUtil = new JWEUtil(rsaUtil);
    }

    // ── encrypt: debe devolver un token JWE válido (no vacío, no el texto original) ──

    @Test
    void encrypt_DebeRetornarTokenJweNoVacio() {
        String plainText = "{\"amount\":100,\"type\":\"DEPOSIT\"}";

        String token = jweUtil.encrypt(plainText);

        assertNotNull(token);
        assertFalse(token.isBlank());
        // Un token JWE tiene 5 partes separadas por puntos
        assertEquals(5, token.split("\\.").length);
    }

    @Test
    void encrypt_TokenNODebeContenerTextoOriginal() {
        String plainText = "datos-secretos-bancarios";

        String token = jweUtil.encrypt(plainText);

        assertFalse(token.contains(plainText), "El token cifrado no debe exponer el texto plano");
    }

    // ── decrypt: el ciclo completo encrypt → decrypt debe preservar el mensaje ──

    @Test
    void decrypt_CicloCompleto_RecuperaTextoOriginal() {
        String original = "{\"amount\":500,\"accountId\":\"ACC-001\"}";

        String token = jweUtil.encrypt(original);
        String recovered = jweUtil.decrypt(token);

        assertEquals(original, recovered);
    }

    @Test
    void decrypt_ConTokenInvalido_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> jweUtil.decrypt("token.invalido.no.es.jwe"));
    }

    // ── mensajes de error descriptivos ──

    @Test
    void decrypt_MensajeErrorContieneContexto() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> jweUtil.decrypt("basura"));

        assertTrue(ex.getMessage().contains("JWE"),
                "El mensaje de error debe mencionar JWE para facilitar el debugging");
    }
}
