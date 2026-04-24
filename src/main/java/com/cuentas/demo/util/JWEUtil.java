package com.cuentas.demo.util;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.crypto.RSAEncrypter;
import org.springframework.stereotype.Component;

import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;

@Component
public class JWEUtil {

    private final RSAUtil rsaUtil;

    public JWEUtil(RSAUtil rsaUtil) {
        this.rsaUtil = rsaUtil;
    }

    public String encrypt(String plainText) {
        try {
            JWEHeader header = new JWEHeader(
                    JWEAlgorithm.RSA_OAEP_256,
                    EncryptionMethod.A256GCM);

            JWEObject jweObject = new JWEObject(header, new Payload(plainText));
            jweObject.encrypt(new RSAEncrypter((RSAPublicKey) rsaUtil.getPublicKey()));

            return jweObject.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Error al cifrar el mensaje con JWE", e);
        }
    }

    public String decrypt(String jweToken) {
        try {
            JWEObject jweObject = JWEObject.parse(jweToken);
            jweObject.decrypt(new RSADecrypter(rsaUtil.getPrivateKey()));
            return jweObject.getPayload().toString();
        } catch (ParseException | JOSEException e) {
            throw new IllegalArgumentException("Error al descifrar el token JWE", e);
        }
    }
}
