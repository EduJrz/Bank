package com.cuentas.demo.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class RSAUtil {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public RSAUtil(
            @Value("${rsa.public-key-path:keys/public_key.pem}") String publicKeyPath,
            @Value("${rsa.private-key-path:keys/private_key.pem}") String privateKeyPath) throws GeneralSecurityException, IOException {

        Path pubPath = Paths.get(publicKeyPath);
        Path privPath = Paths.get(privateKeyPath);

        if (Files.exists(pubPath) && Files.exists(privPath)) {
            this.publicKey = loadPublicKey(pubPath);
            this.privateKey = loadPrivateKey(privPath);
        } else {
            throw new IllegalStateException("No se encontraron las llaves RSA en las rutas configuradas.");
        }
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    private PublicKey loadPublicKey(Path path) throws GeneralSecurityException, IOException {
        byte[] der = decodePem(Files.readString(path));
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    }

    private PrivateKey loadPrivateKey(Path path) throws GeneralSecurityException, IOException {
        byte[] der = decodePem(Files.readString(path));
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    private byte[] decodePem(String pem) {
        String base64 = pem
                .replaceAll("-----BEGIN [^-]+-----", "")
                .replaceAll("-----END [^-]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(base64);
    }
}
