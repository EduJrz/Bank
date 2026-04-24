package com.cuentas.demo.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class RSAUtilTest {

    @TempDir
    Path tempDir;

    private Path pubPath;
    private Path privPath;

    @BeforeEach
    void setUp() throws Exception {
        pubPath = tempDir.resolve("public.pem");
        privPath = tempDir.resolve("private.pem");

        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(2048);
        KeyPair pair = keyPairGen.generateKeyPair();

        String pubPem = "-----BEGIN PUBLIC KEY-----\n" +
                Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(pair.getPublic().getEncoded()) +
                "\n-----END PUBLIC KEY-----\n";

        String privPem = "-----BEGIN PRIVATE KEY-----\n" +
                Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(pair.getPrivate().getEncoded()) +
                "\n-----END PRIVATE KEY-----\n";

        Files.writeString(pubPath, pubPem);
        Files.writeString(privPath, privPem);
    }

    @Test
    void testRSAUtilInitialization_ShouldLoadKeysFromValidPaths() throws Exception {
        RSAUtil rsaUtil = new RSAUtil(pubPath.toString(), privPath.toString());
        
        assertNotNull(rsaUtil.getPublicKey());
        assertNotNull(rsaUtil.getPrivateKey());
    }

    @Test
    void testRSAUtilInitialization_ShouldThrowException_WhenFileNotFound() {
        String badPath = tempDir.resolve("notfound.pem").toString();
        String validPrivPath = privPath.toString();
        
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> new RSAUtil(badPath, validPrivPath));
        
        assertEquals("No se encontraron las llaves RSA en las rutas configuradas.", ex.getMessage());
    }
}
